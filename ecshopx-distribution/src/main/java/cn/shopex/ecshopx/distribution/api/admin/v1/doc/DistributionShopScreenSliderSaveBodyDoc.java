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
 * 仅 OpenAPI 文档；保存轮播请求体（{@code @FlexibleBody Map}，ShopScreenController:759-772 →
 * ShopScreenSliderSaveService.saveSlider:54-70）。
 * title/sub_title 必填（null/0/空白 → 422）；style_params/image_list 必填（JSON 对象/数组或字符串，非法 → 422）；
 * distributor_id 可选（默认 0，非数字 → 422）；desc_status 可选；company_id/slide_id 仅更新分支可选。
 * 按 company_id + distributor_id 命中已有则更新、否则新增；成功返回轮播行（8 键）。
 */
@Schema(name = "DistributionShopScreenSliderSaveBody")
public class DistributionShopScreenSliderSaveBodyDoc {

	@Schema(description = "标题（必填；null/0/空白 → 422「请填写标题」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例轮播")
	public String title;

	@Schema(description = "副标题（必填；null/0/空白 → 422「请填写副标题」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "副标题")
	public String sub_title;

	@Schema(description = "样式参数（必填；JSON 对象或字符串，非法 → 422「请填写样式参数」/「JSON 格式无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "{\"shape\":\"circle\"}")
	public Object style_params;

	@Schema(description = "图片列表（必填；JSON 数组或字符串，非法 → 422「请选择图片」/「JSON 格式无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"https://cdn.example.com/1.jpg\"]")
	public Object image_list;

	@Schema(description = "店铺 ID（可选，默认 0；非数字 → 422「distributor_id 格式错误」）", nullable = true, example = "1")
	public Long distributor_id;

	@Schema(description = "描述状态（可选；真值开启，假值关闭；新增缺省 false）", nullable = true, example = "true")
	public Boolean desc_status;

	@Schema(description = "公司 ID（可选；仅更新分支，须正整数 → 否则 422「company_id 无效」）", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "轮播 ID（可选；仅更新分支，非数字 → 422「slide_id 格式错误」）", nullable = true, example = "1")
	public Long slide_id;
}