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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；排序发布撤回请求体（{@code @FlexibleBody Map}，ShopScreenController:362-394 →
 * ShopScreenAdvertisementUpdateService.updateAdvertisement:46-117）。
 * inputdata 必填（对象数组；非数组/元素非对象 → 422「请求体 inputdata 须为 JSON 数组，元素为对象」；空数组 → 直接成功）。
 * 每元素 id 必填（缺 → 422「参数有误」；不存在 → 422「未查询到更新数据」）；release_status/sort 至少其一（均缺 → 422「参数有误」）；
 * 发布时已发布数 ≥3 → 422「已发布广告不能超过3条」。
 */
@Schema(name = "DistributionShopScreenAdUpdateBody")
public class DistributionShopScreenAdUpdateBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(implementation = DistributionShopScreenAdUpdateItemDoc.class),
			arraySchema = @Schema(description = "广告更新项数组（必填；空数组直接成功；元素须为对象）"))
	public List<DistributionShopScreenAdUpdateItemDoc> inputdata;

	@Schema(name = "DistributionShopScreenAdUpdateItem")
	public static class DistributionShopScreenAdUpdateItemDoc {

		@Schema(description = "广告 ID（必填；缺 → 422「参数有误」；不存在 → 422「未查询到更新数据」）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
		public Long id;

		@Schema(description = "发布状态（可选；真值发布并置 release_time，假值撤回 release_time=0；已发布 ≥3 → 422）",
				nullable = true, example = "true")
		public Boolean release_status;

		@Schema(description = "排序（可选；与 release_status 至少其一）", nullable = true, example = "1")
		public Integer sort;
	}
}