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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订单行折扣明细元素（**动态键透传**：discount_info JSON 解析出的对象键集运行时决定；
 * 无 discount_info 时由 coupon/member_discount_desc JSON 构造并附 type=coupon_discount/member_discount）。
 * 固定可证键 type（见 OrderDiscountInfoSupport.findCouponEntryFromDiscountInfo 消费端）；样例为 desc 构造形态。
 */
@Schema(name = "SupplierOrderListItemDiscount")
public class SupplierOrderListItemDiscountDoc {

	@Schema(description = "折扣类型（desc 构造时恒 coupon_discount/member_discount；JSON 透传时按原值，消费端识别 coupon_discount/cash_discount）",
			example = "coupon_discount")
	public String type;

	@Schema(description = "其余键运行时透传（来自 discount_info/desc JSON，如优惠金额/名称；样例含示意键）",
			example = "{\"coupon_discount\":500,\"name\":\"满减券\"}")
	public java.util.Map<String, Object> extra;
}
