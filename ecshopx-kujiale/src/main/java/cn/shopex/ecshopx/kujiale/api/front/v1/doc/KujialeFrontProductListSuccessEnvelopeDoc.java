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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 渲染图商品列表成功信封（标准 ApiResult，front KuController.getProductListByPicId）。
 * 证据：{@code KujialeH5ProductListByPicIdService.build}——data 恒 2 键：
 * goods_list：pic_id → goods_rel.obs_brand_good_id → designer_goods.brand_good_code → items（item_bn+company+approved）→
 * goods 详情门面（getDetailForH5Kujiale）；**详情异常/null/含 status_code → 该行降级为 []**（不中断整表）；
 * pic_info：渲染图 12 键（pano_link 非空时 www.kujiale.com → pano53.p.kujiale.com 替换）；查无 → []。
 * company_id 未传 → approved 匹配恒失败 → goods_list=[]（不报错）。只读。
 */
@Schema(name = "KujialeFrontProductListSuccessEnvelope")
public class KujialeFrontProductListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "渲染图商品数据（2 键）")
	public KujialeFrontProductListDataDoc data;

	@Schema(name = "KujialeFrontProductListData")
	public static class KujialeFrontProductListDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "商品详情行数组（**元素双形态**：KujialeFrontProductDetailRow 详情对象 或 []（单行降级：详情异常/null/含 status_code）；无关联 → []）"),
				schema = @Schema(oneOf = {KujialeFrontProductDetailRowDoc.class}))
		public List<Object> goods_list;

		@Schema(description = "渲染图信息双形态：12 键行（pano_link 已域名替换）或 []（查无）",
				oneOf = {KujialeFrontWorksPicDoc.class})
		public Object pic_info;
	}
}