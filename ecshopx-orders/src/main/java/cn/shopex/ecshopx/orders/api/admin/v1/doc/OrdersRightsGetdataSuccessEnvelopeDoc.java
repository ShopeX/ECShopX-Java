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
 * 仅 OpenAPI 文档；用户权益数据成功信封（**标准 ApiResult**，RightsController.getRightsListData:184）。
 * data 恒 1 键 list（**无 total_count/pager**——分页后过滤，页内行数可少于 pageSize）。
 * 证据：RightsAdminGetRightsListDataService.getRightsListData:61-222——rights 按 end_time ASC 分页
 * （page<1 归 1，pageSize 夹 1..100）→ toTimesCardRow 19 键 → **仅保留 is_valid 且 can_reservation 真值行**
 * （is_not_limit_num=2 且剩余 0 或预约数≥total_num → 置 invalid 剔除；预约计数取前 100 条 system/success/not_to_shop/to_the_shop 记录）
 * → 追加 label_id/label_name（label_infos 首元素）→ valid 优先排序 → resource_level_id 对应 materialIds
 * **全标签包含过滤**（label_infos 非空且任一 label_id 不在集合 → 剔除；label_infos null/[] 保留）。
 * 副作用：无（只读 rights/reservation_record/资源等级）；GET 不触发 @ShopLog。@Activated(routeAlias="order.rights.list")。
 */
@Schema(name = "OrdersRightsGetdataSuccessEnvelope")
public class OrdersRightsGetdataSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "权益数据（恒 1 键）")
	public OrdersRightsGetdataDataDoc data;

	@Schema(name = "OrdersRightsGetdataData")
	public static class OrdersRightsGetdataDataDoc {

		@Schema(description = "可预约权益行数组（页内过滤后 valid 优先；每行 19 键 + label_id/label_name 条件键；无 → []）")
		public List<OrdersRightsGetdataRowDoc> list;
	}

	/** 权益行。证据：RightsTimesCardRowFactory.toTimesCardRow:39-81（19 键）+ getRightsListData:153-166 追加 2 条件键。 */
	@Schema(name = "OrdersRightsGetdataRow")
	public static class OrdersRightsGetdataRowDoc {

		@Schema(description = "权益 ID", example = "1")
		public Long rights_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "可预约（**int 0/1**；本列表仅保留 1）", example = "1")
		public Integer can_reservation;

		@Schema(description = "权益名称（商品名）", example = "示例服务")
		public String rights_name;

		@Schema(description = "权益副标题", example = "")
		public String rights_subname;

		@Schema(description = "权益来源", example = "管理员手动添加")
		public String rights_from;

		@Schema(description = "手机号（解密）", example = "13800000000")
		public String mobile;

		@Schema(description = "总次数（null 归 0）", example = "10")
		public Long total_num;

		@Schema(description = "已消费次数（null 归 0）", example = "2")
		public Long total_consum_num;

		@Schema(description = "生效时间（Unix 秒；可 null）", example = "1700000000")
		public Integer start_time;

		@Schema(description = "到期时间（Unix 秒；可 null=永久）", example = "1735660800")
		public Integer end_time;

		@Schema(description = "订单号（**字符串**；null → 空串）", example = "202311010001")
		public String order_id;

		@Schema(description = "标签数组（存储 JSON 解码；证实键 label_id/label_name；null/空/解码失败 → null）", example = "[{\"label_id\":1,\"label_name\":\"示例标签\"}]")
		public List<Map<String, Object>> label_infos;

		@Schema(description = "权益状态：valid 等", example = "valid")
		public String status;

		@Schema(description = "次数限制类型：1 不限次 / 2 限次（可 null）", example = "2")
		public Integer is_not_limit_num;

		@Schema(description = "是否有效（end_time≥now；限次时剩余>0 且预约数不超额；本列表恒 true）", example = "true")
		public Boolean is_valid;

		@Schema(description = "剩余次数（不限次 → **-1**；否则 total_num−total_consum_num）", example = "8")
		public Long total_surplus_num;

		@Schema(description = "首标签 ID（条件键：label_infos 首元素 label_id 非 null 时追加）", example = "1")
		public Object label_id;

		@Schema(description = "首标签名（条件键：label_infos 首元素 label_name 非 null 时追加）", example = "示例标签")
		public String label_name;
	}
}