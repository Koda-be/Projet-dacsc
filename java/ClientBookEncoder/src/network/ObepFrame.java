package network;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.ProtocolException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/** Encoding for OBEP requests and decoding for OBEP responses. */
public final class ObepFrame {
    private static final int HEADER_LENGTH = 24;
    private static final int MAX_BODY_LENGTH = 0xFFFF;
    private static final HexFormat HEX = HexFormat.of().withUpperCase();

    private ObepFrame() {
    }

    public enum Command {
        LOGIN, LOGOUT, GETAUTH, GETSUBJ, ADDAUTH, ADDSUBJ, ADDBOOK;

        private String wireName() {
            return name() + " ".repeat(7 - name().length());
        }
    }

    public enum Status {
        SUCCESS, FAILURE
    }

    public record Response(Command command, Status status, String body) {
    }

    static byte[] encodeRequest(Command command, String body) {
        if (body.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("OBEP request body contains a NUL character");
        }

        ByteBuffer encoded;
        try {
            encoded = StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(body));
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("OBEP request body cannot be encoded as UTF-8", e);
        }

        int textLength = encoded.remaining();
        int bodyLength = textLength == 0 ? 0 : textLength + 1;
        if (bodyLength > MAX_BODY_LENGTH) {
            throw new IllegalArgumentException("OBEP request body exceeds 65535 bytes including its terminator");
        }

        String header = HEX.toHexDigits(bodyLength, 4) + "|" + command.wireName() + "|RE|       #";
        byte[] frame = new byte[HEADER_LENGTH + bodyLength];
        System.arraycopy(header.getBytes(StandardCharsets.US_ASCII), 0, frame, 0, HEADER_LENGTH);
        // A newly allocated byte array already contains the final NUL when there is a body.
        encoded.get(frame, HEADER_LENGTH, textLength);
        return frame;
    }

    static Response readResponse(InputStream input, Command expectedCommand) throws IOException {
        String header = new String(readExactly(input, HEADER_LENGTH, "header"), StandardCharsets.US_ASCII);
        if (header.charAt(4) != '|' || header.charAt(12) != '|'
                || header.charAt(15) != '|' || header.charAt(23) != '#') {
            throw new ProtocolException("Invalid OBEP header separators");
        }

        int bodyLength;
        try {
            bodyLength = HexFormat.fromHexDigits(header, 0, 4);
        } catch (NumberFormatException e) {
            throw new ProtocolException("Invalid OBEP body length");
        }
        if (!header.substring(5, 12).equals(expectedCommand.wireName())) {
            throw new ProtocolException("OBEP response command does not match " + expectedCommand);
        }
        if (!header.substring(13, 15).equals("AN")) {
            throw new ProtocolException("Expected an OBEP answer");
        }

        Status status = switch (header.substring(16, 23)) {
            case "SUCCESS" -> Status.SUCCESS;
            case "FAILURE" -> Status.FAILURE;
            default -> throw new ProtocolException("Invalid OBEP response status");
        };
        if (bodyLength == 0) {
            return new Response(expectedCommand, status, "");
        }

        byte[] body = readExactly(input, bodyLength, "body");
        for (int i = 0; i < body.length - 1; i++) {
            if (body[i] == 0) {
                throw new ProtocolException("Unexpected NUL before the end of the OBEP body");
            }
        }
        if (body[body.length - 1] != 0) {
            throw new ProtocolException("Missing OBEP body terminator");
        }

        String text = StandardCharsets.UTF_8.newDecoder()
                .decode(ByteBuffer.wrap(body, 0, body.length - 1))
                .toString();
        return new Response(expectedCommand, status, text);
    }

    private static byte[] readExactly(InputStream input, int length, String part) throws IOException {
        byte[] bytes = input.readNBytes(length);
        if (bytes.length != length) {
            throw new EOFException("Incomplete OBEP " + part + ": received " + bytes.length + " of " + length + " bytes");
        }
        return bytes;
    }
}
