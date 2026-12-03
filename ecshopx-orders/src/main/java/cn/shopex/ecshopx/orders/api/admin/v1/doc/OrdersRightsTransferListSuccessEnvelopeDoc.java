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
 * 仅 OpenAPI 文档；转赠权益列表成功信封（**标准 ApiResult**，RightsController.transferRightsList:749）。
 * data 恒 2 键 list/total_count（**list 在前**，RightsAdminTransferRightsListService.transferRightsList:158-161）。
 * 过滤：company_id + rights_id（真值且 parseLong 成功才精确，非法忽略）
 * + mobile（真值 → **加密后 (mobile=enc OR transfer_mobile=enc)**）
 * + user_id（真值且 parseLong 成功 → (user_id=uid OR transfer_user_id=uid)）。0/空白视为未传。
 * page 缺省 1（<1 归 1）；pageSize 缺省 20（≤0 归 20，**上限 1000**）；排序 created DESC。
 * 行恒 12 键：转赠日志 11 键（**无 updated**；mobile/transfer_mobile 存储值原样〔通常密文〕）
 * + rights_name（按本页 rights_id 集合查 rights〔end_time ASC **上限 100**〕，rights_id null/查无/超上限 → null）。
 * DataPass 遮罩（@DataPass；属性/query x-datapass-block 真值）：mobile/transfer_mobile 非 null →
 * **先解密再 maskMobile**（前3+******+第10位起；解密不变则按原文掩码）。
 * 副作用：无（只读 + 权益名 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="order.rights.transfer.list")。
 */
@Schema(name = "OrdersRightsTransferListSuccessEnvelope")
public class OrdersRightsTransferListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键，list 在前）")
	public OrdersRightsTransferListDataDoc data;

	@Schema(name = "OrdersRightsTransferListData")
	public static class OrdersRightsTransferListDataDoc {

		@Schema(description = "转赠日志行数组（每行恒 12 键；无数据 []）")
		public List<OrdersRightsTransferListRowDoc> list;

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;
	}

	/** 转赠日志行。证据：transferRightsList:115-133 + RightsTransferLogs 域。 */
	@Schema(name = "OrdersRightsTransferListRow", description = "转赠日志行（恒 12 键，无 updated）")
	public static class OrdersRightsTransferListRowDoc {

		@Schema(description = "日志 ID", example = "1")
		public Long id;

		@Schema(description = "权益 ID（可 null）", example = "1")
		public Long rights_id;

		@Schema(description = "原会员用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "转让目标用户 ID", example = "2")
		public Long transfer_user_id;

		@Schema(description = "原会员手机号（**存储值原样，通常密文**；DataPass 开启 → 解密后前3+******+第10位起；可 null）",
				example = "enc:xxxx")
		public String mobile;

		@Schema(description = "转让目标手机号（存储值原样〔转赠端写入明文，历史行可能密文〕；DataPass 开启 → 掩码；可 null）",
				example = "13900139000")
		public String transfer_mobile;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "操作备注（可 null）", example = "客户申请转让")
		public String remark;

		@Schema(description = "操作员 ID（可 null；转赠端未写入）", example = "null")
		public Long operator_id;

		@Schema(description = "操作员名（可 null；转赠端未写入）", example = "null")
		public String operator;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "权益名称（本页 rights_id 查 rights〔end_time ASC 上限 100〕；rights_id null/查无/超上限 → null）",
				example = "示例权益")
		public String rights_name;
	}
}