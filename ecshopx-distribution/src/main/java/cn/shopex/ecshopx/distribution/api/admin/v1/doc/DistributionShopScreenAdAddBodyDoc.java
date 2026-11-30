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
 * 仅 OpenAPI 文档；添加广告请求体（{@code @FlexibleBody Map}，ShopScreenController:145-158 →
 * ShopScreenAdvertisementCreateService.addAdvertisement:51-147）。
 * title/media_url/thumb_img 必填（null/0/空白 → 校验失败）；media_type 必填（image/video）；distributor_id 可选（默认 0，非数字 → 422）；release_status 可选（真值发布并置 release_time）。
 * 全空 → 422「广告参数出错」；title 缺 → 422「广告必填」；字段校验失败 → 422「参数错误.」+ errors。
 */
@Schema(name = "DistributionShopScreenAdAddBody")
public class DistributionShopScreenAdAddBodyDoc {

	@Schema(description = "标题（必填；null/0/空白 → 校验失败）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例广告")
	public String title;

	@Schema(description = "图片/视频地址（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/media.jpg")
	public String media_url;

	@Schema(description = "缩略图（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/thumb.jpg")
	public String thumb_img;

	@Schema(
			description = "媒体类型（必填；image/video）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"image", "video"},
			example = "image")
	public String media_type;

	@Schema(description = "店铺 ID（可选，默认 0；非数字 → 422「distributor_id 格式错误」）", nullable = true, example = "0")
	public Long distributor_id;

	@Schema(description = "发布状态（可选；真值发布并置 release_time=当前，假值 release_time=0）", nullable = true, example = "true")
	public Boolean release_status;
}