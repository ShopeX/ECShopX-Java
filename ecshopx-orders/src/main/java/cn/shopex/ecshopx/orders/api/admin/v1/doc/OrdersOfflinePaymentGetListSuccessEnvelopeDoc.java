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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；线下转账列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * OfflinePaymentController.getList:82）。data 恒 2 键 total_count/list。
 * 证据：{@code OfflinePaymentGetListService.getList:47-69}——过滤同导出（OfflinePaymentAdminQueryFilterBuilder）+
 * id DESC；COUNT>0 才分页查询（page 缺省 1/pageSize 缺省 20，LeadingNumberParser 前导数字宽松解析，无 <1 归一）；
 * total_count 超 int 截断 Integer.MAX_VALUE；行 = OfflinePayment 域 SNAKE_CASE 24 键
 * （OfflinePaymentAdminListRowAssembler.toListRowMap:38-58，**voucher_pic 覆写为解码数组**，null/空/失败 → []）。
 * 副作用：无（只读 + 会员手机号 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="order.offline_payment.get_list")。
 */
@Schema(name = "OrdersOfflinePaymentGetListSuccessEnvelope")
public class OrdersOfflinePaymentGetListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersOfflinePaymentGetListDataDoc data;

	@Schema(name = "OrdersOfflinePaymentGetListData")
	public static class OrdersOfflinePaymentGetListDataDoc {

		@Schema(description = "总数（int；超 Integer.MAX_VALUE 截断）", example = "25")
		public Integer total_count;

		@Schema(description = "转账单行数组（id 降序；每行 24 键；无数据 []）")
		public List<OrdersOfflinePaymentGetListRowDoc> list;
	}

	/** 列表行。证据：OfflinePaymentAdminListRowAssembler.toListRowMap:38-58 + OfflinePayment 域（24 字段）。 */
	@Schema(name = "OrdersOfflinePaymentGetListRow")
	public static class OrdersOfflinePaymentGetListRowDoc {

		@Schema(description = "自增 ID", example = "1")
		public Long id;

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "门店 ID（缺省 0）", example = "0")
		public Long shop_id;

		@Schema(description = "分销商 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "订单金额（分）", example = "9900")
		public Long total_fee;

		@Schema(description = "支付金额（分）", example = "9900")
		public Long pay_fee;

		@Schema(description = "审核状态：0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消", example = "0")
		public Integer check_status;

		@Schema(description = "收款账户 ID", example = "1")
		public Long bank_account_id;

		@Schema(description = "收款账户名称", example = "示例公司")
		public String bank_account_name;

		@Schema(description = "银行账号", example = "6222020200112233445")
		public String bank_account_no;

		@Schema(description = "开户银行", example = "招商银行上海分行")
		public String bank_name;

		@Schema(description = "银联号（可 null）", example = "102290000000")
		public String china_ums_no;

		@Schema(description = "付款账户名（可 null）", example = "张三")
		public String pay_account_name;

		@Schema(description = "付款银行（可 null）", example = "招商银行")
		public String pay_account_bank;

		@Schema(description = "付款账号（可 null）", example = "6222020200112233445")
		public String pay_account_no;

		@Schema(description = "付款流水单号（可 null）", example = "20231101123456")
		public String pay_sn;

		@Schema(description = "付款凭证图片（**解码数组**；存储 null/空串/解码失败 → []）", example = "[\"https://cdn.example.com/voucher.jpg\"]")
		public List<Object> voucher_pic;

		@Schema(description = "转账备注（可 null）", example = "货款")
		public String transfer_remark;

		@Schema(description = "审核人（可 null）", example = "13800000000")
		public String operator_name;

		@Schema(description = "审核备注（可 null）", example = "凭证不清晰")
		public String remark;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer update_time;
	}
}