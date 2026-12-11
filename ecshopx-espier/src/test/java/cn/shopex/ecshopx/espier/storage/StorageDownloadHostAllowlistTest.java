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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StorageDownloadHostAllowlistTest {

	@Test
	void allows_onlyHostsFromActiveOssDriver() {
		StorageProperties props = new StorageProperties();
		props.setDriver("oss");
		props.getOss().getFile().setEndpoint("https://oss-cn-hangzhou.aliyuncs.com");
		props.getOss().getFile().setBucket("demo");
		props.getOss().getImage().setDomain("https://cdn.example.com");
		props.getQiniu().getFile().setDomain("https://qiniu.example.com");

		assertThat(StorageDownloadHostAllowlist.allows(props, "cdn.example.com")).isTrue();
		assertThat(StorageDownloadHostAllowlist.allows(props, "demo.oss-cn-hangzhou.aliyuncs.com")).isTrue();
		assertThat(StorageDownloadHostAllowlist.allows(props, "oss-cn-hangzhou.aliyuncs.com")).isTrue();
		assertThat(StorageDownloadHostAllowlist.allows(props, "qiniu.example.com")).isFalse();
		assertThat(StorageDownloadHostAllowlist.allows(props, "evil.example.com")).isFalse();
	}

	@Test
	void allows_localDriverHostFromConfiguredUrl() {
		StorageProperties props = new StorageProperties();
		props.setDriver("local");
		props.getLocal().setUrl("https://files.example.local/storage");

		assertThat(StorageDownloadHostAllowlist.allows(props, "files.example.local")).isTrue();
		assertThat(StorageDownloadHostAllowlist.allows(props, "localhost")).isFalse();
	}
}
