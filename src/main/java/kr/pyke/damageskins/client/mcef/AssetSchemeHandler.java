package kr.pyke.damageskins.client.mcef;

import kr.pyke.damageskins.DamageSkins;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.cef.callback.CefCallback;
import org.cef.handler.CefResourceHandler;
import org.cef.misc.IntRef;
import org.cef.misc.StringRef;
import org.cef.network.CefRequest;
import org.cef.network.CefResponse;

import java.io.IOException;
import java.io.InputStream;

public class AssetSchemeHandler implements CefResourceHandler {
    private InputStream stateStream = null;
    private String mimeType = "text/html";

    @Override
    public boolean processRequest(CefRequest request, CefCallback callback) {
        String url = request.getURL();
        String path = url.replace("dskin://", "");

        try {
            String[] split = path.split("/", 2);
            if (split.length < 2) {
                callback.cancel();
                return false;
            }

            ResourceLocation location = new ResourceLocation(split[0], "web/" + split[1]);
            var resource = Minecraft.getInstance().getResourceManager().getResource(location);

            if (resource.isPresent()) {
                this.stateStream = resource.get().open();

                String fileName = split[1].toLowerCase();
                if (fileName.endsWith(".css")) { this.mimeType = "text/css"; }
                else if (fileName.endsWith(".js")) { this.mimeType = "text/javascript"; }
                else if (fileName.endsWith(".png")) { this.mimeType = "image/png"; }
                else { this.mimeType = "text/html"; }

                callback.Continue();
                return true;
            }
            else {
                DamageSkins.LOGGER.error("Resource not found via ResourceManager: {}", location);
                callback.cancel();
                return false;
            }
        }
        catch (Exception e) {
            DamageSkins.LOGGER.error("Error loading web resource: {}", path, e);
            callback.cancel();
            return false;
        }
    }

    @Override
    public void getResponseHeaders(CefResponse response, IntRef response_length, StringRef redirectUrl) {
        response.setStatus(200);
        response.setMimeType(mimeType);
        try {
            if (stateStream != null) {
                response_length.set(stateStream.available());
            }
        }
        catch (IOException e) {
            response_length.set(0);
        }
    }

    @Override
    public boolean readResponse(byte[] data_out, int bytes_to_read, IntRef bytes_read, CefCallback callback) {
        try {
            if (stateStream == null || stateStream.available() <= 0) {
                bytes_read.set(0);
                return false;
            }
            int read = stateStream.read(data_out, 0, Math.min(stateStream.available(), bytes_to_read));
            bytes_read.set(read);
            return true;
        }
        catch (IOException e) {
            bytes_read.set(0);
            return false;
        }
    }

    @Override
    public void cancel() {
        try {
            if (stateStream != null) {
                stateStream.close();
            }
        }
        catch (IOException e) {
            DamageSkins.LOGGER.error("Failed to close stream", e);
        }
    }
}