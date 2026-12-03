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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；权益列表成功信封（**标准 ApiResult**，RightsController.getRightsList:231）。
 * data 恒 2 键 list/total_count（RightsAdminGetRightsListService.getRightsList:50-116）。
 * 过滤复用导出端点 RightsExportFilterAssembler（mobile 纯数字闸门/user_id 逗号多值/valid 键存在即生效/
 * date_begin/end → end_time 范围/rights_from/order_id/shop_id 会员交集〔空 → {list:[],total_count:0}〕）；
 * created DESC 分页（page 缺省 1，pageSize 缺省 20 夹 1..1000）。
 * 行 = toTimesCardRow 19 键 + operator_desc/created/updated 追加 + **order_id 覆写 Long（null → 0）**；
 * **不做 getdata 的可预约/有效性过滤**（全部行返回）。DataPass 遮罩（属性/query x-datapass-block 真值）→ mobile 脱敏。
 * 副作用：无（只读 + 会员/店铺 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="order.rights.list.get")。
 */
@Schema(name = "OrdersRightsListSuccessEnvelope")
public class OrdersRightsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersRightsListDataDoc data;

	@Schema(name = "OrdersRightsListData")
	public static class OrdersRightsListDataDoc {

		@Schema(description = "总条数（Long；空店铺形态恒 0）", example = "25")
		public Long total_count;

		@Schema(description = "权益行数组（created 降序；每行 22 键；无数据 []）")
		public List<OrdersRightsListRowDoc> list;
	}

	/** 权益行。证据：toTimesCardRow:39-81（19 键）+ getRightsList:92-99 追加/覆写。 */
	@Schema(name = "OrdersRightsListRow")
	public static class OrdersRightsListRowDoc {

		@Schema(description = "权益 ID", example = "1")
		public Long rights_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "可预约（**int 0/1**）", example = "1")
		public Integer can_reservation;

		@Schema(description = "权益名称（商品名）", example = "示例服务")
		public String rights_name;

		@Schema(description = "权益副标题", example = "")
		public String rights_subname;

		@Schema(description = "权益来源", example = "管理员手动添加")
		public String rights_from;

		@Schema(description = "手机号（解密；DataPass 遮罩时脱敏 138****0000）", example = "13800000000")
		public String mobile;

		@Schema(description = "总次数（null 归 0）", example = "10")
		public Long total_num;

		@Schema(description = "已消费次数（null 归 0）", example = "2")
		public Long total_consum_num;

		@Schema(description = "生效时间（Unix 秒；可 null）", example = "1700000000")
		public Integer start_time;

		@Schema(description = "到期时间（Unix 秒；可 null=永久）", example = "1735660800")
		public Integer end_time;

		@Schema(description = "订单 ID（**Long 覆写**；null → 0，区别于 getdata 的字符串形态）", example = "202311010001")
		public Long order_id;

		@Schema(description = "标签数组（存储 JSON 解码；证实键 label_id/label_name；null/空/解码失败 → null）", example = "[{\"label_id\":1,\"label_name\":\"示例标签\"}]")
		public List<Map<String, Object>> label_infos;

		@Schema(description = "权益状态：valid 等", example = "valid")
		public String status;

		@Schema(description = "次数限制类型：1 不限次 / 2 限次（可 null）", example = "2")
		public Integer is_not_limit_num;

		@Schema(description = "是否有效（end_time≥now；限次时剩余>0）", example = "true")
		public Boolean is_valid;

		@Schema(description = "剩余次数（不限次 → **-1**；否则 total_num−total_consum_num）", example = "8")
		public Long total_surplus_num;

		@Schema(description = "操作描述（存储值；可 null）", example = "")
		public String operator_desc;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer updated;
	}
}