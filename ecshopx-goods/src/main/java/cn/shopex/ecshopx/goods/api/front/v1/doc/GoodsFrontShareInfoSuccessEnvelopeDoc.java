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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分享商品信息成功信封（标准 ApiResult）。方法级 @FrontAuth（user_id 缺失/≤0 → 401）；path item_id 宽松 Long 非法/<1 → 422 商品不存在或者已下架。
 * getSimpleInfoForWxappShare 无行 → 422 同文案。只读。
 */
@Schema(name = "GoodsFrontShareInfoSuccessEnvelope")
public class GoodsFrontShareInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分享信息 data（基础 5 键 + 分享配置 3 键 + 条件键 url_key）")
	public GoodsFrontShareInfoData data;

	@Schema(name = "GoodsFrontShareInfoData", description = "分享商品信息")
	public static class GoodsFrontShareInfoData {

		@Schema(description = "商品 SKU id（Long；null 保留）", example = "101", nullable = true)
		public Long item_id;

		@Schema(description = "商品名（可 null）", example = "口罩", nullable = true)
		public String item_name;

		@Schema(description = "简介（可 null）", nullable = true)
		public String brief;

		@Schema(description = "销售价（分；Long；null 保留）", example = "10000", nullable = true)
		public Long price;

		@Schema(description = "分享图列表（url+isCode 2 键；无图 []）")
		public java.util.List<GoodsFrontSharePicDoc> pics;

		@Schema(description = "自定义分享图 URL（goods_ext_config.share_pic；未配置为 \"\"）", example = "https://img/share.jpg")
		public String share_pic;

		@Schema(description = "自定义分享标题（goods_ext_config.share_title；未配置为 \"\"）", example = "OpenMove 骨传导运动耳机")
		public String share_title;

		@Schema(description = "自定义分享描述（goods_ext_config.share_desc；未配置为 \"\"）", example = "轻量舒适，开放双耳")
		public String share_desc;

		@Schema(description = "商品 URL 别名（条件键：goods_ext_config.url_key 非空时下发）", example = "openmove")
		public String url_key;
	}
}
