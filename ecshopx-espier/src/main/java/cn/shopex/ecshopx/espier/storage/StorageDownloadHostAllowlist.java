/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.espier.storage;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * ECX-11667：从当前 {@code ecshopx.storage.driver} 配置解析允许的下载 host（忽略大小写）。
 */
public final class StorageDownloadHostAllowlist {

	private StorageDownloadHostAllowlist() {}

	public static boolean allows(StorageProperties props, String host) {
		if (props == null || host == null || host.isBlank()) {
			return false;
		}
		return hostsFor(props).contains(normalizeHost(host));
	}

	public static Set<String> hostsFor(StorageProperties props) {
		Set<String> hosts = new LinkedHashSet<>();
		if (props == null) {
			return hosts;
		}
		String driver = props.getDriver() == null ? "" : props.getDriver().trim().toLowerCase(Locale.ROOT);
		switch (driver) {
			case "local" -> addRaw(hosts, props.getLocal().getUrl());
			case "oss" -> addOss(hosts, props.getOss());
			case "qiniu" -> addQiniu(hosts, props.getQiniu());
			case "aws" -> addAws(hosts, props.getAws());
			case "cosv5", "cos" -> addCos(hosts, props.getCos());
			default -> {
				/* unknown driver → empty allowlist */
			}
		}
		return hosts;
	}

	private static void addOss(Set<String> hosts, StorageProperties.Oss oss) {
		if (oss == null) {
			return;
		}
		addOssDisk(hosts, oss.getFile());
		addOssDisk(hosts, oss.getImage());
		addOssDisk(hosts, oss.getVideo());
	}

	private static void addOssDisk(Set<String> hosts, StorageProperties.Oss.DiskEndpoint disk) {
		if (disk == null) {
			return;
		}
		addRaw(hosts, disk.getDomain());
		String endpointHost = hostOf(disk.getEndpoint());
		addHost(hosts, endpointHost);
		String bucket = disk.getBucket() == null ? "" : disk.getBucket().trim();
		if (!bucket.isEmpty() && endpointHost != null && !endpointHost.isBlank()) {
			addHost(hosts, bucket + "." + endpointHost);
		}
	}

	private static void addQiniu(Set<String> hosts, StorageProperties.Qiniu qiniu) {
		if (qiniu == null) {
			return;
		}
		addRaw(hosts, qiniu.getFile() == null ? null : qiniu.getFile().getDomain());
		addRaw(hosts, qiniu.getImage() == null ? null : qiniu.getImage().getDomain());
		addRaw(hosts, qiniu.getVideo() == null ? null : qiniu.getVideo().getDomain());
	}

	private static void addAws(Set<String> hosts, StorageProperties.Aws aws) {
		if (aws == null) {
			return;
		}
		addRaw(hosts, aws.getEndpoint());
		String bucket = aws.getBucket() == null ? "" : aws.getBucket().trim();
		String region = aws.getRegion() == null ? "" : aws.getRegion().trim();
		if (!bucket.isEmpty() && !region.isEmpty()) {
			addHost(hosts, bucket + ".s3." + region + ".amazonaws.com");
			addHost(hosts, bucket + ".s3-" + region + ".amazonaws.com");
		}
	}

	private static void addCos(Set<String> hosts, StorageProperties.Cos cos) {
		if (cos == null) {
			return;
		}
		addCosDisk(hosts, cos.getFile());
		addCosDisk(hosts, cos.getImage());
		addCosDisk(hosts, cos.getVideo());
	}

	private static void addCosDisk(Set<String> hosts, StorageProperties.Cos.CosDisk disk) {
		if (disk == null) {
			return;
		}
		addRaw(hosts, disk.getCdn());
		String bucket = disk.getBucket() == null ? "" : disk.getBucket().trim();
		String region = disk.getRegion() == null ? "" : disk.getRegion().trim();
		if (!bucket.isEmpty() && !region.isEmpty()) {
			addHost(hosts, bucket + ".cos." + region + ".myqcloud.com");
		}
	}

	private static void addRaw(Set<String> hosts, String raw) {
		addHost(hosts, hostOf(raw));
	}

	private static void addHost(Set<String> hosts, String host) {
		if (host == null || host.isBlank()) {
			return;
		}
		hosts.add(normalizeHost(host));
	}

	private static String hostOf(String raw) {
		if (raw == null) {
			return null;
		}
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		try {
			URI uri;
			if (trimmed.contains("://")) {
				uri = URI.create(trimmed);
			} else if (trimmed.startsWith("//")) {
				uri = URI.create("https:" + trimmed);
			} else {
				uri = URI.create("https://" + trimmed);
			}
			String host = uri.getHost();
			if (host != null && !host.isBlank()) {
				return host;
			}
		} catch (IllegalArgumentException ignored) {
			// fall through
		}
		int slash = trimmed.indexOf('/');
		String candidate = slash >= 0 ? trimmed.substring(0, slash) : trimmed;
		int colon = candidate.indexOf(':');
		if (colon > 0) {
			candidate = candidate.substring(0, colon);
		}
		return candidate.isBlank() ? null : candidate;
	}

	private static String normalizeHost(String host) {
		String h = host.trim().toLowerCase(Locale.ROOT);
		while (h.endsWith(".")) {
			h = h.substring(0, h.length() - 1);
		}
		return h;
	}
}
