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
 * 仅 OpenAPI 文档；权益核销列表成功信封（**标准 ApiResult**，RightsLogsController.getLogsList:56）。
 * data 恒 2 键 list/total_count（RightsLogsListService.getLogsList:133-232）。
 * 过滤：mobile/name/shop_id/user_id **前导数字宽松解析**（parseIntLooseAsInt，0/无前导数字 → 忽略；
 * mobile → 加密 salesperson_mobile 列、name → attendant 列、shop_id → 字符串列）；
 * time_start_begin/end → **end_time ≥/< 原串**（**非数字 token → 422「导出有误，日期时间参数有误」**）；
 * created DESC 分页（page 缺省 1，pageSize 缺省 20 夹 1..1000）。
 * 行恒 19 键：12 存储键（salesperson_mobile 解密）+ shop_name（wx_shops 查无 → 「未知」）+
 * name（rights_logs_shop_salesperson 按手机号查 admin/verification_clerk，解密，查无 → 「未知」）+
 * user_name/user_sex/user_mobile（会员信息，空 → 「未知」）。
 * DataPass 遮罩：salesperson_mobile 恒脱敏；user_name≠「未知」时 user_name/user_mobile 脱敏。
 * 副作用：无（只读 + 店铺/导购/会员 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="rights.log.list")。
 */
@Schema(name = "OrdersRightsLogListSuccessEnvelope")
public class OrdersRightsLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersRightsLogListDataDoc data;

	@Schema(name = "OrdersRightsLogListData")
	public static class OrdersRightsLogListDataDoc {

		@Schema(description = "总条数", example = "25")
		public Long total_count;

		@Schema(description = "核销记录行数组（created 降序；每行 19 键；无数据 []）")
		public List<OrdersRightsLogListRowDoc> list;
	}

	/** 核销记录行。证据：getLogsList:160-214 + RightsLog 域。 */
	@Schema(name = "OrdersRightsLogListRow")
	public static class OrdersRightsLogListRowDoc {

		@Schema(description = "核销记录 ID", example = "1")
		public Long rights_log_id;

		@Schema(description = "权益 ID", example = "1")
		public Long rights_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "店铺 ID（**字符串**存储列）", example = "1")
		public String shop_id;

		@Schema(description = "权益名称", example = "示例服务")
		public String rights_name;

		@Schema(description = "权益副标题", example = "")
		public String rights_subname;

		@Schema(description = "本次核销次数", example = "1")
		public Long consum_num;

		@Schema(description = "核销员标识（存储值，通常为手机号字符串）", example = "13800000000")
		public String attendant;

		@Schema(description = "核销员手机号（解密；DataPass 遮罩时恒脱敏）", example = "13800000000")
		public String salesperson_mobile;

		@Schema(description = "核销时间（**字符串**存储列）", example = "1700000000")
		public String end_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "店铺名称（wx_shops.store_name；查无 → 「未知」）", example = "示例门店")
		public String shop_name;

		@Schema(description = "核销员姓名（按手机号查 admin/verification_clerk 导购，解密；查无/空 → 「未知」）", example = "张三")
		public String name;

		@Schema(description = "会员用户名（空 → 「未知」；遮罩且非未知时脱敏）", example = "user1")
		public String user_name;

		@Schema(description = "会员性别（存储值字符串化；缺失/null → 「未知」）", example = "1")
		public String user_sex;

		@Schema(description = "会员手机号（空 → 「未知」；遮罩且 user_name 非未知时脱敏）", example = "13900000000")
		public String user_mobile;
	}
}