package cn.shopex.ecshopx.mcp.auth.user;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Buffers status/headers/body so a late {@link UserMcpOAuthChallenge} can replace an
 * already-written Streamable SSE tool result with HTTP 401.
 */
final class ChallengeAwareResponse extends HttpServletResponseWrapper {

	private final ByteArrayOutputStream content = new ByteArrayOutputStream();
	private final Map<String, List<String>> headers = new LinkedHashMap<>();
	private final ServletOutputStream outputStream = new BufferingServletOutputStream();
	private PrintWriter writer;
	private int status = HttpServletResponse.SC_OK;
	private String characterEncoding = StandardCharsets.UTF_8.name();
	private boolean committedToClient;

	ChallengeAwareResponse(HttpServletResponse response) {
		super(response);
	}

	@Override
	public void setStatus(int sc) {
		this.status = sc;
	}

	@Override
	public int getStatus() {
		return status;
	}

	@Override
	public void setHeader(String name, String value) {
		List<String> values = new ArrayList<>(1);
		values.add(value);
		headers.put(name, values);
	}

	@Override
	public void addHeader(String name, String value) {
		headers.computeIfAbsent(name, key -> new ArrayList<>(2)).add(value);
	}

	@Override
	public void setIntHeader(String name, int value) {
		setHeader(name, Integer.toString(value));
	}

	@Override
	public void addIntHeader(String name, int value) {
		addHeader(name, Integer.toString(value));
	}

	@Override
	public void setDateHeader(String name, long date) {
		setHeader(name, Long.toString(date));
	}

	@Override
	public void addDateHeader(String name, long date) {
		addHeader(name, Long.toString(date));
	}

	@Override
	public boolean containsHeader(String name) {
		return headers.containsKey(name);
	}

	@Override
	public String getHeader(String name) {
		List<String> values = headers.get(name);
		return values == null || values.isEmpty() ? null : values.get(0);
	}

	@Override
	public Collection<String> getHeaders(String name) {
		List<String> values = headers.get(name);
		return values == null ? List.of() : List.copyOf(values);
	}

	@Override
	public Collection<String> getHeaderNames() {
		return List.copyOf(headers.keySet());
	}

	@Override
	public void setContentType(String type) {
		setHeader("Content-Type", type);
	}

	@Override
	public String getContentType() {
		return getHeader("Content-Type");
	}

	@Override
	public void setCharacterEncoding(String charset) {
		if (charset != null && !charset.isBlank()) {
			this.characterEncoding = charset;
		}
	}

	@Override
	public String getCharacterEncoding() {
		return characterEncoding;
	}

	@Override
	public ServletOutputStream getOutputStream() {
		return outputStream;
	}

	@Override
	public PrintWriter getWriter() {
		if (writer == null) {
			writer = new PrintWriter(new OutputStreamWriter(content, Charset.forName(characterEncoding)));
		}
		return writer;
	}

	@Override
	public void flushBuffer() {
		// Keep buffered until final commit decision.
	}

	@Override
	public void resetBuffer() {
		content.reset();
		if (writer != null) {
			writer = new PrintWriter(new OutputStreamWriter(content, Charset.forName(characterEncoding)));
		}
	}

	@Override
	public void reset() {
		status = HttpServletResponse.SC_OK;
		headers.clear();
		resetBuffer();
	}

	@Override
	public boolean isCommitted() {
		return committedToClient;
	}

	void sendUnauthorized(String wwwAuthenticate) throws IOException {
		HttpServletResponse raw = (HttpServletResponse) getResponse();
		if (!raw.isCommitted()) {
			raw.resetBuffer();
		}
		raw.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		raw.setHeader("WWW-Authenticate", wwwAuthenticate);
		committedToClient = true;
	}

	void copyToClient() throws IOException {
		if (writer != null) {
			writer.flush();
		}
		HttpServletResponse raw = (HttpServletResponse) getResponse();
		raw.setStatus(status);
		for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
			boolean first = true;
			for (String value : entry.getValue()) {
				if (first) {
					raw.setHeader(entry.getKey(), value);
					first = false;
				}
				else {
					raw.addHeader(entry.getKey(), value);
				}
			}
		}
		if (characterEncoding != null) {
			raw.setCharacterEncoding(characterEncoding);
		}
		content.writeTo(raw.getOutputStream());
		raw.flushBuffer();
		committedToClient = true;
	}

	private final class BufferingServletOutputStream extends ServletOutputStream {
		@Override
		public boolean isReady() {
			return true;
		}

		@Override
		public void setWriteListener(WriteListener writeListener) {
			// unused for buffered MCP tool responses
		}

		@Override
		public void write(int b) {
			content.write(b);
		}

		@Override
		public void write(byte[] b, int off, int len) {
			content.write(b, off, len);
		}
	}
}
