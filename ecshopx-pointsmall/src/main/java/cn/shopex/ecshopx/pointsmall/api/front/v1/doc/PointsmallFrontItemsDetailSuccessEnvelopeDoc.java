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

package cn.shopex.ecshopx.pointsmall.api.front.v1.doc;

import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDetailDataDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；点商城商品详情成功信封（标准 ApiResult，pointsmall front ItemsController.getItemsDetail →
 * goods PointsmallItemsFrontDetailServiceImpl.getDetailPayload + PointsmallItemsH5DetailAssembler.buildDetail）。
 * **data 三形态**：
 * 1) 命中 → allOf 复用后台 PointsmallItemsDetailData 基底（H5 组装器与后台同源 62 键 entityToDetailMap +
 *    regions_id 数组/item_category_main/item_total_store/origincountry 2 键/tax_rate、cross_border_tax 恒 0/
 *    normal 分支规格 6 键/videos_url、tencent_vid 条件）+ **H5 差量段**（activity_type=normal/cur/no_post/
 *    store 覆写 item_total_store/rate_status/tdk_data 条件；attribute_ids/attr_values_custom H5 保留〔后台移除〕；
 *    **H5 无 item_params_list/item_spec_list**）；
 * 2) **校验兜底**：validator 不过/assembler 空 → data 恒 {item_id:0}（见 Zero 信封）；
 * 3) 商品查无/非 approved/goods_id 非法 → 嵌入 422 商品不存在或者已下架（局部 handler）。
 * 副作用：无（只读 SELECT + Redis 评价开关读）。
 */
@Schema(name = "PointsmallFrontItemsDetailSuccessEnvelope")
public class PointsmallFrontItemsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "商品详情（基底后台 PointsmallItemsDetailData + H5 差量段；H5 无 item_params_list/item_spec_list，"
					+ "attribute_ids/attr_values_custom 保留）",
			allOf = {PointsmallItemsDetailDataDoc.class, PointsmallFrontItemsDetailDiffDoc.class})
	public Object data;

	/** H5 差量段。证据：getDetailPayload 追加/覆写。 */
	@Schema(name = "PointsmallFrontItemsDetailDiff", description = "H5 详情差量（追加 5 键 + tdk_data 条件 + attribute_ids/attr_values_custom 保留）")
	public static class PointsmallFrontItemsDetailDiffDoc {

		@Schema(description = "活动类型（H5 恒 normal）", example = "normal")
		public String activity_type;

		@Schema(description = "默认货币（6-8 键，见 PointsmallFrontCur）")
		public PointsmallFrontItemsListSuccessEnvelopeDoc.PointsmallFrontCurDoc cur;

		@Schema(description = "不配送区域配置（运费模板 nopost_conf JSON 解码 List/Map；无模板/解析失败 → []）", example = "[]")
		public Object no_post;

		@Schema(description = "评价开关（Redis TradeRateSetting rate_status；缺失 → false）", example = "true")
		public Boolean rate_status;

		@Schema(
				description = "TDK 设置（**条件键**：is_tdk=1；{title,mate_description,mate_keywords}，模板变量展开、逗号转下划线、"
						+ "tdk_content 覆写；3 键）",
				example = "{\"title\":\"\",\"mate_description\":\"\",\"mate_keywords\":\"\"}")
		public Object tdk_data;

		@Schema(description = "属性 ID 集（**H5 保留**，后台详情移除；normal 分支）", example = "[]")
		public Object attribute_ids;

		@Schema(description = "自定义属性值（**H5 保留**；空 → []）", example = "[]")
		public Object attr_values_custom;
	}

	/** 校验兜底 {item_id:0}。 */
	@Schema(name = "PointsmallFrontItemsDetailZeroEnvelope", description = "商品详情校验兜底信封（data 恒 {item_id:0}）")
	public static class PointsmallFrontItemsDetailZeroEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "兜底（恒 1 键）")
		public PointsmallFrontItemsDetailZeroDataDoc data;
	}

	@Schema(name = "PointsmallFrontItemsDetailZeroData")
	public static class PointsmallFrontItemsDetailZeroDataDoc {

		@Schema(description = "恒 0（validator 不过/组装为空）", example = "0")
		public Integer item_id;
	}
}