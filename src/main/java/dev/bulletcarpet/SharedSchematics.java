package dev.bulletcarpet;

import com.google.gson.*;
import io.netty.buffer.Unpooled;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import litematica.data.DataManager;
import litematica.schematic.ISchematic;
import litematica.schematic.placement.SchematicPlacement;
import malilib.util.data.json.JsonUtils;
import litematica.schematic.placement.SubRegionPlacement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.nbt.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.text.LiteralText;

public final class SharedSchematics {
    public static final String CHANNEL = "bc:schematics";
    private static final int MAX_FILE = 16 * 1024 * 1024, CHUNK = 24576;
    public static final SharedSchematics INSTANCE = new SharedSchematics();
    public final List<NbtCompound> pageEntries = new ArrayList<>();
    private final Map<String, NbtCompound> known = new HashMap<>();
    private final Map<String, SchematicPlacement> loaded = new HashMap<>();
    private final Queue<String> queuedLoads = new ArrayDeque<>();
    private ClientPlayNetworkHandler connection;
    private Upload upload;
    private Download download;
    private String requestedDownload;
    public boolean enabled;
    public int page, pageSize = 8, total, offset;
    public String search = "";
    private int listRequest;
    private final List<NbtCompound> catalog = new ArrayList<>(), incomingCatalog = new ArrayList<>();
    private boolean listing;
    private int incomingTotal;
    private long listActivity;
    public String status = "Waiting for server sharing settings";
    private long activity;
    private int dimension;

    public void tick(Minecraft mc) {
        if (connection != mc.getNetworkHandler()) reset(mc.getNetworkHandler());
        if (mc.player == null) return;
        if (dimension != mc.player.dimension) { removeLoaded(); dimension = mc.player.dimension; queuedLoads.clear(); cancel(); }
        try {
            if (listing && System.currentTimeMillis() - listActivity > 10000) { listing = false; status = "Catalog refresh timed out; use Refresh to retry"; }
            if ((upload != null || download != null || requestedDownload != null) && System.currentTimeMillis() - activity > 45000) throw new IOException("Schematic transfer timed out");
            if (upload != null && upload.ready && !upload.sent && System.currentTimeMillis() - upload.lastSent >= 20) {
                if (upload.offset < upload.bytes.length) {
                    int end = Math.min(upload.bytes.length, upload.offset + CHUNK); NbtCompound chunk = message("Chunk");
                    chunk.putString("Transfer", upload.token); chunk.putInt("Offset", upload.offset); chunk.putByteArray("Data", Arrays.copyOfRange(upload.bytes, upload.offset, end)); send(chunk);
                    upload.offset = end; upload.ready = false; upload.lastSent = System.currentTimeMillis(); activity = upload.lastSent; status = "Uploading " + upload.offset * 100L / upload.bytes.length + "%";
                } else { NbtCompound end = message("EndUpload"); end.putString("Transfer", upload.token); send(end); upload.sent = true; activity = System.currentTimeMillis(); status = "Server is checking the schematic"; }
            }
            if (enabled && !busy() && !queuedLoads.isEmpty()) load(queuedLoads.remove());
        } catch (Exception e) { failure(e.getMessage()); }
    }
    public void receive(PacketByteBuf bytes) {
        try {
            if (connection != Minecraft.getInstance().getNetworkHandler()) reset(Minecraft.getInstance().getNetworkHandler());
            NbtCompound data = bytes.readNbtCompound();
            if (data == null || bytes.isReadable()) throw new IOException("Invalid sharing response");
            activity = System.currentTimeMillis();
            switch (data.getString("Action")) {
                case "Status":
                    enabled = data.getBoolean("Enabled");
                    if (!enabled) { cancelLocal(); removeLoaded(); known.clear(); pageEntries.clear(); catalog.clear(); incomingCatalog.clear(); listing = false; total = 0; status = "Sharing is disabled. Ask an operator to enable schematicShare."; }
                    else { status = "Sharing enabled"; refresh(); }
                    break;
                case "List":
                    if (!listing || data.contains("Request", 3) && data.getInt("Request") != listRequest) break;
                    int listedPage = data.getInt("Page"), listedTotal = data.getInt("Total");
                    int listedOffset = data.contains("Offset", 3) ? data.getInt("Offset") : listedPage * 12;
                    NbtList entries = data.getList("Entries", 10);
                    if (listedPage < 0 || listedTotal < 0 || listedTotal > 256 || listedOffset != incomingCatalog.size() || entries.size() > Math.min(12, listedTotal - listedOffset) || (listedOffset != 0 && listedTotal != incomingTotal)) throw new IOException("Shared catalog changed; use Refresh to retry");
                    incomingTotal = listedTotal; listActivity = System.currentTimeMillis();
                    for (int i = 0; i < entries.size(); i++) { NbtCompound entry = entries.getCompound(i); validateEntry(entry); incomingCatalog.add(entry); }
                    if (incomingCatalog.size() < incomingTotal) {
                        if (entries.size() != 12) throw new IOException("Incomplete shared catalog page");
                        requestCatalogPage();
                    } else {
                        listing = false; catalog.clear(); catalog.addAll(incomingCatalog); incomingCatalog.clear();
                        for (NbtCompound entry : catalog) known.put(entry.getString("Id"), entry);
                        showWindow();
                        if (!busy()) status = "";
                    }
                    break;
                case "Ready": if (upload != null && upload.token.equals(data.getString("Transfer"))) { if (data.getInt("Offset") != upload.offset) throw new IOException("Incorrect upload acknowledgement"); upload.ready = true; status = "Uploading " + upload.offset * 100L / upload.bytes.length + "%"; } break;
                case "Uploaded": if (upload != null && upload.token.equals(data.getString("Transfer"))) { upload = null; status = "Shared with the server"; refresh(); } break;
                case "Changed":
                    NbtCompound changed = data.getCompound("Entry"); validateEntry(changed); String id = changed.getString("Id"); known.put(id, changed);
                    if (loaded.containsKey(id)) queueLoad(id);
                    refresh(); break;
                case "Deleted":
                    String removed = UUID.fromString(data.getString("Id")).toString(); known.remove(removed);
                    SchematicPlacement placement = loaded.remove(removed); if (placement != null) DataManager.getSchematicPlacementManager().removeSchematicPlacement(placement);
                    queuedLoads.remove(removed); if (download != null && removed.equals(download.entry.getString("Id"))) cancel();
                    status = "Shared schematic removed"; refresh(); break;
                case "Download": beginDownload(data); break;
                case "Chunk": receiveChunk(data); break;
                case "Downloaded": finishDownload(data); break;
                case "Error": failure(data.getString("Message")); break;
                default: throw new IOException("Unknown sharing response");
            }
        } catch (Exception e) { failure(e.getMessage() == null ? "Unable to read shared schematic" : e.getMessage()); }
    }
    public boolean busy() { return upload != null || download != null || requestedDownload != null; }
    public NbtCompound entry(String id) { return known.get(id); }
    public void refresh() {
        if (!enabled) return;
        incomingCatalog.clear(); listing = true; listActivity = System.currentTimeMillis(); requestCatalogPage();
    }
    private void requestCatalogPage() {
        NbtCompound data = message("List"); data.putInt("Page", incomingCatalog.size() / 12);
        data.putInt("Request", ++listRequest); data.putInt("PageSize", 12); send(data);
    }
    public void showWindow() {
        String query = search.toLowerCase(java.util.Locale.ROOT);
        List<NbtCompound> matches = new ArrayList<>();
        for (NbtCompound entry : catalog) if (entry.getString("Name").toLowerCase(java.util.Locale.ROOT).contains(query) || entry.getString("Author").toLowerCase(java.util.Locale.ROOT).contains(query)) matches.add(entry);
        total = matches.size(); offset = Math.max(0, Math.min(Math.max(0, total - pageSize), offset)); page = offset / pageSize;
        pageEntries.clear(); pageEntries.addAll(matches.subList(offset, Math.min(total, offset + pageSize)));
    }
    public void share(String updating) {
        share(updating, DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement());
    }
    public void share(String updating, SchematicPlacement placement) {
        try {
            if (!enabled || busy()) throw new IOException("Sharing is unavailable or a transfer is active");
            if (placement == null) throw new IOException("Select a Litematica placement to share first");
            ISchematic schematic = placement.getSchematic();
            if (schematic == null) throw new IOException("Litematica could not load the schematic of this placement");
            NbtCompound data = (NbtCompound) schematic.getClass().getMethod("toTag").invoke(schematic);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (OutputStream limited = new FilterOutputStream(bytes) {
                int size;
                public void write(int b) throws IOException { if (++size > MAX_FILE) throw new IOException("Schematic exceeds 16 MiB"); out.write(b); }
                public void write(byte[] b, int off, int len) throws IOException { if (len > MAX_FILE - size) throw new IOException("Schematic exceeds 16 MiB"); size += len; out.write(b, off, len); }
            }) { NbtIo.writeCompressed(data, limited); }
            NbtCompound original = updating == null ? null : known.get(updating);
            if (updating != null && (original == null || !original.getBoolean("CanManage"))) throw new IOException("Only the author or an operator can update this share");
            upload = new Upload(bytes.toByteArray()); activity = System.currentTimeMillis();
            NbtCompound begin = message("BeginUpload"); begin.putString("Transfer", upload.token); begin.putString("Id", updating == null ? "" : updating);
            begin.putLong("Revision", original == null ? 0 : original.getLong("Revision")); begin.putString("Name", placement.getName());
            begin.putString("Placement", sharedSettings(placement).toString()); begin.putInt("Bytes", upload.bytes.length); begin.putString("Hash", hash(upload.bytes)); send(begin);
            status = "Requesting upload";
        } catch (Exception e) { failure(e.getMessage() == null ? "Unable to share selected placement" : e.getMessage()); }
    }
    public void delete(String id) {
        NbtCompound entry = known.get(id); if (entry == null || !entry.getBoolean("CanManage") || busy()) return;
        NbtCompound request = message("Delete"); request.putString("Id", id); request.putLong("Revision", entry.getLong("Revision")); send(request);
    }
    public boolean rename(String id, long revision, String name) {
        NbtCompound entry = known.get(id);
        if (!enabled || busy() || entry == null || !entry.getBoolean("CanManage")) return false;
        if (name.isEmpty() || name.length() > 96 || name.chars().anyMatch(c -> Character.isISOControl(c) || c == 167)) {
            status = "Use 1–96 characters without control or formatting codes"; return false;
        }
        NbtCompound request = message("Rename"); request.putString("Id", id); request.putLong("Revision", revision); request.putString("Name", name); send(request);
        return true;
    }
    private void queueLoad(String id) { if (!queuedLoads.contains(id) && queuedLoads.size() < 32) queuedLoads.add(id); }
    public void load(String id) {
        try {
            NbtCompound entry = known.get(id); if (entry == null || !enabled) throw new IOException("Shared schematic is unavailable");
            if (entry.getInt("Dimension") != Minecraft.getInstance().player.dimension) throw new IOException("Join dimension " + entry.getInt("Dimension") + " to load this placement");
            if (busy()) { queueLoad(id); return; }
            Path file = cacheFile(entry);
            if (Files.isRegularFile(file) && Files.size(file) == entry.getInt("Bytes") && hash(Files.readAllBytes(file)).equals(entry.getString("Hash"))) {
                loadPlacement(entry, file); status = "Loaded shared overlay"; return;
            }
            NbtCompound request = message("Download"); request.putString("Id", id); requestedDownload = id; activity = System.currentTimeMillis(); send(request); status = "Requesting schematic";
        } catch (Exception e) { failure(e.getMessage() == null ? "Unable to load shared schematic" : e.getMessage()); }
    }
    private Path cacheRoot() throws IOException {
        String address = Minecraft.getInstance().getCurrentServerEntry() == null ? "unknown" : Minecraft.getInstance().getCurrentServerEntry().ip;
        Path root = litematica.util.LitematicaDirectories.getSchematicsBaseDirectory().resolve(".kisde-shared").resolve(hash(address.getBytes(StandardCharsets.UTF_8)).substring(0, 16)); Files.createDirectories(root); return root;
    }
    private Path cacheFile(NbtCompound entry) throws IOException {
        Path directory = cacheRoot().resolve(UUID.fromString(entry.getString("Id")).toString()); Files.createDirectories(directory); return directory.resolve(entry.getString("Hash") + ".litematic");
    }
    private void beginDownload(NbtCompound data) throws IOException {
        if (download != null || upload != null) throw new IOException("Unexpected simultaneous download");
        NbtCompound entry = data.getCompound("Entry"); validateEntry(entry);
        if (!enabled || !entry.getString("Id").equals(requestedDownload)) throw new IOException("Unrequested shared download");
        requestedDownload = null; known.put(entry.getString("Id"), entry);
        if (entry.getInt("Dimension") != Minecraft.getInstance().player.dimension) throw new IOException("Shared dimension changed");
        String token = UUID.fromString(data.getString("Transfer")).toString(); Path temp = Files.createTempFile(cacheRoot(), "incoming-", ".tmp");
        download = new Download(token, entry, temp, Files.newOutputStream(temp)); status = "Downloading schematic";
    }
    private void receiveChunk(NbtCompound data) throws IOException {
        if (download == null || !download.token.equals(data.getString("Transfer"))) return;
        byte[] chunk = data.getByteArray("Data");
        if (data.getInt("Offset") != download.offset || chunk.length == 0 || chunk.length > CHUNK || chunk.length > download.entry.getInt("Bytes") - download.offset) throw new IOException("Invalid shared download chunk");
        download.stream.write(chunk); download.offset += chunk.length; status = "Downloading " + download.offset * 100L / download.entry.getInt("Bytes") + "%";
    }
    private void finishDownload(NbtCompound data) throws Exception {
        if (download == null || !download.token.equals(data.getString("Transfer"))) return;
        Download complete = download; download = null; complete.stream.close();
        try {
            if (complete.offset != complete.entry.getInt("Bytes") || !hash(Files.readAllBytes(complete.path)).equals(complete.entry.getString("Hash"))) throw new IOException("Shared file checksum mismatch");
            Path destination = cacheFile(complete.entry); Files.move(complete.path, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            NbtCompound current = known.get(complete.entry.getString("Id"));
            if (current != null && current.getLong("Revision") != complete.entry.getLong("Revision")) { queueLoad(current.getString("Id")); return; }
            if (current != null) { loadPlacement(complete.entry, destination); status = "Downloaded and loaded shared overlay"; }
        } finally { Files.deleteIfExists(complete.path); }
    }
    private void loadPlacement(NbtCompound entry, Path file) throws Exception {
        SharedSchematicValidation.validate(file, entry.getString("Placement"));
        JsonObject json = new JsonParser().parse(SharedSchematicValidation.placement(entry.getString("Placement"))).getAsJsonObject();
        json.addProperty("schematic", file.toAbsolutePath().toString()); json.addProperty("name", entry.getString("Name")); json.addProperty("enabled", true); json.addProperty("locked", true);
        SchematicPlacement placement = SchematicPlacement.createFromJson(json);
        if (placement == null) throw new IOException("Invalid shared placement settings");
        if (!placement.isSchematicLoaded()) throw new IOException("Litematica could not load the shared schematic");
        placement.setShouldBeSaved(false);
        SchematicPlacement old = loaded.remove(entry.getString("Id")); if (old != null) DataManager.getSchematicPlacementManager().removeSchematicPlacement(old);
        DataManager.getSchematicPlacementManager().addSchematicPlacement(placement, true); loaded.put(entry.getString("Id"), placement);
    }
    /** The placement format that the server and the LiteLoader version of this mod read. */
    private static JsonObject sharedSettings(SchematicPlacement placement) {
        JsonObject json = new JsonObject();
        json.add("origin", JsonUtils.blockPosToJson(placement.getPosition()));
        json.addProperty("rotation", placement.getRotation().name());
        json.addProperty("mirror", placement.getMirror().name());
        JsonArray regions = new JsonArray();
        for (SubRegionPlacement region : placement.getAllSubRegions()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("name", region.getName());
            entry.add("placement", region.toJson());
            regions.add(entry);
        }
        if (regions.size() > 0) json.add("placements", regions);
        return json;
    }
    private static void validateEntry(NbtCompound entry) throws IOException {
        try { UUID.fromString(entry.getString("Id")); UUID.fromString(entry.getString("Owner")); }
        catch (IllegalArgumentException e) { throw new IOException("Invalid shared schematic identity", e); }
        SharedSchematicValidation.placement(entry.getString("Placement"));
        if (!entry.getString("Hash").matches("[0-9a-f]{64}") || entry.getInt("Bytes") <= 0 || entry.getInt("Bytes") > MAX_FILE || entry.getString("Placement").length() > 16384 || entry.getString("Name").length() > 96) throw new IOException("Invalid shared schematic metadata");
    }
    public void cancel() { if (busy() && connection != null) send(message("Cancel")); cancelLocal(); }
    private void cancelLocal() {
        upload = null; requestedDownload = null;
        if (download != null) { try { download.stream.close(); Files.deleteIfExists(download.path); } catch (IOException ignored) {} download = null; }
    }
    private void removeLoaded() {
        if (Minecraft.getInstance().world != null) for (SchematicPlacement placement : loaded.values()) {
            if (DataManager.getSchematicPlacementManager().getAllSchematicPlacements().contains(placement)) DataManager.getSchematicPlacementManager().removeSchematicPlacement(placement);
        }
        loaded.clear(); queuedLoads.clear();
    }
    private void reset(ClientPlayNetworkHandler next) { cancelLocal(); removeLoaded(); known.clear(); pageEntries.clear(); catalog.clear(); incomingCatalog.clear(); listing = false; enabled = false; search = ""; page = total = offset = listRequest = 0; connection = next; dimension = Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.dimension; status = "Waiting for server sharing settings"; }
    private void failure(String text) {
        listing = false; incomingCatalog.clear(); cancel(); status = text == null ? "Schematic sharing failed" : text.substring(0, Math.min(text.length(), 256));
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.sendMessage(new LiteralText("[Kisde-Carpet] " + status));
    }
    private static NbtCompound message(String action) { NbtCompound data = new NbtCompound(); data.putString("Action", action); return data; }
    private void send(NbtCompound data) {
        if (connection == null) return;
        PacketByteBuf bytes = new PacketByteBuf(Unpooled.buffer());
        try { bytes.writeNbtCompound(data); if (bytes.readableBytes() > 32767) throw new IOException("Sharing request too large"); connection.sendPacket(new CustomPayloadC2SPacket(CHANNEL, bytes)); }
        catch (IOException e) { if (bytes.refCnt() > 0) bytes.release(); throw new IllegalArgumentException(e.getMessage(), e); }
    }
    private static String hash(byte[] bytes) {
        try { MessageDigest digest = MessageDigest.getInstance("SHA-256"); StringBuilder text = new StringBuilder(); for (byte b : digest.digest(bytes)) text.append(String.format("%02x", b & 255)); return text.toString(); }
        catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }
    private static final class Upload {
        final String token = UUID.randomUUID().toString(); final byte[] bytes; int offset; boolean ready, sent; long lastSent;
        Upload(byte[] bytes) { this.bytes = bytes; }
    }
    private static final class Download {
        final String token; final NbtCompound entry; final Path path; final OutputStream stream; int offset;
        Download(String token, NbtCompound entry, Path path, OutputStream stream) { this.token = token; this.entry = entry; this.path = path; this.stream = stream; }
    }
}
