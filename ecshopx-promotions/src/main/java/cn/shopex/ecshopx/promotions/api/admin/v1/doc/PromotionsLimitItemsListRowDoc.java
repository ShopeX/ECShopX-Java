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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；限购商品列表行（LimitPromotionLimitItemsListService.getLimitItems，恒 9 键）。
 * 基础行来自 promotions_limit_item（**仅 item_type=normal 且 distributor_id>0 的店铺行**，平台行不出现），item_id ASC。
 * item_name/item_bn 来自 items 目录 lookup（名称空白/查无 → 「未知商品」本地化；货号查无 ""）；
 * shop_code/shop_name 来自分销员 lookup（查无 ""）；no=倒序序号 total_count-(page-1)*pageSize-i。
 */
@Schema(name = "PromotionsLimitItemsListRow")
public class PromotionsLimitItemsListRowDoc {

	@Schema(description = "限购活动 ID（null → 0）", example = "1")
	public Long limit_id;

	@Schema(description = "商品 item ID（null → 0）", example = "101")
	public Long item_id;

	@Schema(description = "限购数量（null → 0）", example = "2")
	public Long limit_num;

	@Schema(description = "店铺 distributor ID（>0；null → 0）", example = "5")
	public Long distributor_id;

	@Schema(description = "倒序序号（total_count-(page-1)*pageSize-行索引；跨页递减）", example = "2")
	public Long no;

	@Schema(description = "商品名（items 目录；空白/查无 → 「未知商品」本地化）", example = "口罩")
	public String item_name;

	@Schema(description = "商品货号（items 目录 item_bn；查无 \"\"）", example = "BN1001")
	public String item_bn;

	@Schema(description = "店铺码（分销员 shop_code；查无 \"\"）", example = "S001")
	public String shop_code;

	@Schema(description = "店铺名（分销员 name；查无 \"\"；本端点不做多语言覆盖）", example = "旗舰店")
	public String shop_name;
}