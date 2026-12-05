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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；大屏轮播 data 命中形态（SliderColumnNamesDataMapper.toColumnNamesData 恒 8 键）。style_params/image_list JSON 列解码（空白 → {}/[]；非法 JSON → 同样空形态）；**键值动态**（管理端保存透传，样例 shape/content/dot 等见管理端默认模板与保存样例）。无配置（店铺与总部均无）→ data=[]（非本对象）。
 */
@Schema(name = "DistributionSliderData")
public class DistributionSliderDataDoc {

	@Schema(description = "轮播 id（null → 0）", example = "1")
	public Long slide_id;

	@Schema(description = "标题", example = "示例轮播")
	public String title;

	@Schema(description = "副标题", example = "副标题")
	public String sub_title;

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "风格参数（JSON 解码对象；空白/非法 → {}；键由管理端保存决定，如 shape/content/dot/dotColor）", example = "{\"shape\":\"circle\"}")
	public Object style_params;

	@Schema(description = "轮播图列表（JSON 解码；空白/非法 → []；元素形态由管理端保存决定，如 URL 字符串数组）", example = "[\"https://cdn.example.com/1.jpg\"]")
	public Object image_list;

	@Schema(description = "图片描述状态（Boolean.TRUE 判定）", example = "true")
	public Boolean desc_status;

	@Schema(description = "店铺 id（0 总部）", example = "1")
	public Long distributor_id;
}
