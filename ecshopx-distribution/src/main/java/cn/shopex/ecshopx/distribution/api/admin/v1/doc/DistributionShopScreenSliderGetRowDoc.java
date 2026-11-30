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
 * 仅 OpenAPI 文档；轮播图数据行（SliderColumnNamesDataMapper.toColumnNamesData:40-64；无记录时 ShopScreenSliderGetService.buildDefaultSliderPayload）。
 * 8 键：slide_id 仅存在轮播记录时出现（默认载荷无此键，共 7 键）；title/sub_title/company_id/style_params/image_list/desc_status/distributor_id 恒在。
 * style_params 为样式参数对象（默认载荷含 content/dot/dotColor 等）；image_list 为图片数组（默认 []）；desc_status 记录态 Boolean、默认态字符串 "true"。
 */
@Schema(name = "DistributionShopScreenSliderGetRow", description = "轮播图数据行（8 键，slide_id 条件出现）")
public class DistributionShopScreenSliderGetRowDoc {

	@Schema(description = "轮播 ID（仅存在轮播记录时出现；默认载荷无此键）", nullable = true, example = "1")
	public Long slide_id;

	@Schema(description = "标题（默认 \"\"）", example = "示例轮播")
	public String title;

	@Schema(description = "副标题（默认 \"\"）", example = "")
	public String sub_title;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "样式参数对象（JSON 解析；默认载荷含 content/current/dot/dotColor/dotCover/dotLocation/interval/numNavShape/padded/rounded/shape/spacing）")
	public Object style_params;

	@Schema(description = "图片列表（JSON 解析数组；默认 []）")
	public Object image_list;

	@Schema(description = "描述状态（记录态 Boolean；默认态字符串 \"true\"）", example = "true")
	public Object desc_status;

	@Schema(description = "店铺（分销员）ID", example = "1")
	public Long distributor_id;
}