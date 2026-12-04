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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长订单列表 data（恒 3 键 list/pager/statistics）。
 * **双分支**：is_seller=1 且 JWT chief_id>0 → 团长分支（本团长关联单 IN + statistics 实算）；否则会员分支（user_id 过滤 + statistics 恒 0）。
 * 行 = orders 端 normal 族订单行（**schema 复用 OrdersListNormalRow**：基础 126 + decorate ~30 + post 追加）+ 社区 enrich（community_info 19 键/member 47 键/source_name/distributor_info/distributor_name/self_delivery_operator_mobile/name/orders_purchase_info/total_num/auto_cancel_seconds/items[].sale_price 条件）+ 售后块（can_apply_aftersales/appliedTotalRefundFee/items[].left_aftersales_num/show_aftersales/delivery_item_num ziti 覆盖）。
 */
@Schema(name = "CommunityOrderListData")
public class CommunityOrderListDataDoc {

	@Schema(description = "订单行数组（orders normal 行 + 社区 enrich + 售后块；基础键集见 orders 端 OrdersListNormalRow；社区追加键：community_info〔见 CommunityOrderCommunityInfo〕/member〔见 CommunityOrderMemberBrief〕/source_name/distributor_info/distributor_name/self_delivery_operator_mobile/self_delivery_operator_name/orders_purchase_info/total_num/auto_cancel_seconds/can_apply_aftersales/appliedTotalRefundFee；items 元素追加 sale_price〔条件〕/left_aftersales_num/show_aftersales）")
	public java.util.List<cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersListNormalRowDoc> list;

	@Schema(description = "分页（恒 3 键 count/page_no/page_size，long）", example = "{\"count\":1,\"page_no\":1,\"page_size\":20}")
	public java.util.Map<String, Long> pager;

	@Schema(description = "统计（恒 3 键；团长分支实算〔去除状态过滤后的全量匹配〕：totalFee 分/appliedTotalNum=CANCEL 单数/appliedTotalRefundFee 已申请退款合计；会员分支恒 0）", example = "{\"totalFee\":0,\"appliedTotalNum\":0,\"appliedTotalRefundFee\":0}")
	public java.util.Map<String, Object> statistics;
}
