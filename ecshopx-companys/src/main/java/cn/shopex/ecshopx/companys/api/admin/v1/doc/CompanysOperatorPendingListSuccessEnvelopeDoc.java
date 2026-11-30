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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；管理员挂单列表成功信封，对应
 * {@code ApiResult.ok(OperatorPendingOrderService.listPendingData(...))}：data 恒 2 键 total_count/list。
 * list 行恒 10 键 + 条件键 memberInfo；pending_data 解码（cart 数组经商品富化 / order 对象 / 空数组）。
 * cart 行 = 10 快照键 + 商品富化键（PendingOrderListItemsEnrichmentService）+ item_spec_desc + 条件 medicine_data。
 */
@Schema(name = "CompanysOperatorPendingListSuccessEnvelope")
public class CompanysOperatorPendingListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "挂单分页（恒 2 键，CompanysOperatorPendingListData）")
	public CompanysOperatorPendingListDataDoc data;

	@Schema(name = "CompanysOperatorPendingListData")
	public static class CompanysOperatorPendingListDataDoc {

		@Schema(description = "挂单总数（分页 total）", example = "1")
		public Long total_count;

		@Schema(description = "挂单行列表（元素见 CompanysOperatorPendingListRow）")
		@ArraySchema(schema = @Schema(implementation = CompanysOperatorPendingListRowDoc.class))
		public List<Object> list;
	}

	@Schema(name = "CompanysOperatorPendingListRow")
	public static class CompanysOperatorPendingListRowDoc {

		@Schema(description = "挂单 ID", example = "1")
		public Long pending_id;

		@Schema(description = "租户 ID", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "操作员 ID", example = "1")
		public Long operator_id;

		@Schema(description = "会员 ID", example = "5")
		public Long user_id;

		@Schema(description = "挂单类型（cart / order）", example = "cart")
		public String pending_type;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(
				description = "解码后载荷：cart → 富化行数组；order → {order_id} 对象；空白 → []",
				oneOf = {
					CompanysOperatorPendingListOrderPayloadDoc.class,
					CompanysOperatorPendingListCartRowListDoc.class
				})
		public Object pending_data;

		@Schema(description = "数量合计（cart 为各行 num 之和；order/空白为 0）", example = "2")
		public Integer total_num;

		@Schema(description = "会员摘要（条件键：user_id>0 且会员存在；见 CompanysOperatorPendingListMemberInfo）")
		public CompanysOperatorPendingListMemberInfoDoc memberInfo;
	}

	@Schema(name = "CompanysOperatorPendingListOrderPayload", description = "order 类型载荷（对象）")
	public static class CompanysOperatorPendingListOrderPayloadDoc {

		@Schema(description = "订单号", example = "202411300001")
		public String order_id;
	}

	@Schema(name = "CompanysOperatorPendingListCartRowList", description = "cart 类型载荷（富化行数组）")
	public static class CompanysOperatorPendingListCartRowListDoc
			extends java.util.ArrayList<CompanysOperatorPendingListCartRowDoc> {}

	@Schema(name = "CompanysOperatorPendingListCartRow", description = "cart 行（10 快照键 + 商品富化键）")
	public static class CompanysOperatorPendingListCartRowDoc {

		// ── 快照 10 键 ──
		@Schema(description = "购物车行 ID", example = "10")
		public Long cart_id;

		@Schema(description = "租户 ID", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "操作员 ID", example = "1")
		public Long operator_id;

		@Schema(description = "货品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "数量", example = "2")
		public Long num;

		@Schema(description = "是否勾选（0/1）", example = "1")
		public Integer is_checked;

		@Schema(description = "商品特殊类型", example = "normal")
		public String special_type;

		@Schema(description = "店铺 ID（=distributor_id）", example = "0")
		public Long shop_id;

		@Schema(description = "店铺类型，固定 shop_offline", example = "shop_offline")
		public String shop_type;

		// ── 商品富化键 ──
		@Schema(description = "商品名称（富化；缺省空串）", example = "示例商品")
		public String item_name;

		@Schema(description = "商品编号（富化；缺省空串）")
		public String item_bn;

		@Schema(description = "单价（富化；缺省 0）", example = "19900")
		public Integer price;

		@Schema(description = "图片（富化；pics JSON 解析，空白/非法归空串）")
		public Object pics;

		@Schema(description = "是否药品（富化；缺省 0）", example = "0")
		public Integer is_medicine;

		@Schema(description = "是否处方药（富化；缺省 0）", example = "0")
		public Integer is_prescription;

		@Schema(description = "货品 ID 别名（富化）", example = "1001")
		public Long itemId;

		@Schema(description = "消费类型（富化；恒空串）", example = "")
		public String consumeType;

		@Schema(description = "商品名称别名（富化）")
		public String itemName;

		@Schema(description = "商品编号别名（富化）")
		public String itemBn;

		@Schema(description = "公司 ID 别名（富化；恒空串）", example = "")
		public String companyId;

		@Schema(description = "主分类 ID（富化；恒空串）", example = "")
		public String item_main_cat_id;

		@Schema(description = "无规格标记（富化；恒 false）", example = "false")
		public Boolean nospec;

		@Schema(description = "规格描述（条件键：有规格行时；格式「颜色:红,尺码:L」）")
		public String item_spec_desc;

		@Schema(description = "药品数据（条件键：is_medicine=1 且有药品行；见 CompanysOperatorPendingListMedicineData）")
		public CompanysOperatorPendingListMedicineDataDoc medicine_data;
	}

	@Schema(name = "CompanysOperatorPendingListMedicineData")
	public static class CompanysOperatorPendingListMedicineDataDoc {

		@Schema(description = "货品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "租户 ID", example = "100")
		public Long company_id;

		@Schema(description = "药品类型（缺省 0）", example = "0")
		public Integer medicine_type;

		@Schema(description = "通用名（缺省空串）")
		public String common_name;

		@Schema(description = "剂型（缺省空串）")
		public String dosage;

		@Schema(description = "规格（缺省空串）")
		public String spec;

		@Schema(description = "包装规格（缺省空串）")
		public String packing_spec;

		@Schema(description = "生产厂家（缺省空串）")
		public String manufacturer;

		@Schema(description = "批准文号（缺省空串）")
		public String approval_number;

		@Schema(description = "单位（缺省空串）")
		public String unit;

		@Schema(description = "是否处方药（缺省 0）", example = "0")
		public Integer is_prescription;

		@Schema(description = "特殊通用名（缺省空串）")
		public String special_common_name;

		@Schema(description = "特殊规格（缺省空串）")
		public String special_spec;

		@Schema(description = "审核状态（缺省 0）", example = "0")
		public Integer audit_status;

		@Schema(description = "审核原因（缺省空串）")
		public String audit_reason;

		@Schema(description = "商品类型（缺省空串）")
		public String item_type;

		@Schema(description = "使用提示（缺省空串）")
		public String use_tip;

		@Schema(description = "症状（缺省空串）")
		public String symptom;

		@Schema(description = "最大数量（缺省 0）", example = "0")
		public Integer max_num;

		@Schema(description = "创建时间（缺省 0）", example = "0")
		public Integer created;

		@Schema(description = "更新时间（缺省 0）", example = "0")
		public Integer updated;
	}
}