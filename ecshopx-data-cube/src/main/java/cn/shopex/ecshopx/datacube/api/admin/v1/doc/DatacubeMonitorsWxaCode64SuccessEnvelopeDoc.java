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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取监控的小程序码参数成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", data))}（SourcesMonitorsController:746），
 * data 恒 1 键 base64Image（{@code MonitorsWxaCode64Service.buildBase64Image}:54，
 * "data:image/jpg;base64," + Base64(JPEG)）。
 * 跟踪链接不存在 → 422 monitor_id={id}的跟踪链接不存在；副作用：调用微信 unlimited 小程序码接口生成 JPEG。
 */
@Schema(name = "DatacubeMonitorsWxaCode64SuccessEnvelope")
public class DatacubeMonitorsWxaCode64SuccessEnvelopeDoc {

	@Schema(description = "小程序码（Dingo 信封，仅 data 键）")
	public DatacubeMonitorsWxaCode64DataDoc data;

	@Schema(name = "DatacubeMonitorsWxaCode64Data")
	public static class DatacubeMonitorsWxaCode64DataDoc {

		@Schema(
				description = "Base64 小程序码（data:image/jpg;base64, 前缀 + JPEG Base64）",
				example = "data:image/jpg;base64,/9j/4AAQSkZJRgABAQ==")
		public String base64Image;
	}
}