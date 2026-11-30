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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存门店列表背景图请求体（{@code @FlexibleBody Map}，DistributorController:3329-3351）。
 * background_url 双通道：{@code resolveBackgroundUrl} 优先取 query @RequestParam background_url（非空白），否则取 body background_url。
 * 空白 → BadRequestException「背景图URL不能为空」→ badRequest=DINGO_422 → HTTP 200 嵌入 422。trim 后写 Redis。
 */
@Schema(name = "DistributionListBackgroundSaveBody")
public class DistributionListBackgroundSaveBodyDoc {

	@Schema(
			description = "背景图 URL（必填，trim 后非空；亦可经同名 query 传入，query 优先）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://cdn.example.com/bg.png")
	public String background_url;
}