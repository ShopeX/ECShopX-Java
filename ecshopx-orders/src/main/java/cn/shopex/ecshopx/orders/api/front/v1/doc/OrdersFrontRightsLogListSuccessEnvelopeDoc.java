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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 核销记录成功信封（标准 ApiResult，front RightsController.getRightsLogList）。
 * 证据：RightsFrontWxappGetRightsLogListService.getRightsLogList —— data 恒 2 键 {total_count,list}：
 * rights_log 按 company_id+user_id 过滤，created DESC 分页；行恒 **12 键**
 * （consum_time=e.end_time **字符串**域原样；salesperson_mobile 旧加密解密失败回退原存储值；
 * store_name 按 shop_id 查 wx_shops，查无/异常 → 空串）。
 * **user_id falsy 早退**：{list:[],total_count:[]}（total_count **空数组**，见 EarlyEmpty 信封）。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "OrdersFrontRightsLogListSuccessEnvelope")
public class OrdersFrontRightsLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "核销记录分页（恒 2 键）")
	public OrdersFrontRightsLogListDataDoc data;

	@Schema(name = "OrdersFrontRightsLogListData")
	public static class OrdersFrontRightsLogListDataDoc {

		@Schema(description = "过滤后全量计数", example = "2")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontRightsLogListRowDoc.class),
				arraySchema = @Schema(description = "核销记录行（每行恒 12 键；created DESC）"))
		public List<OrdersFrontRightsLogListRowDoc> list;
	}

	/** 核销记录行 12 键。证据：getRightsLogList 行组装。 */
	@Schema(name = "OrdersFrontRightsLogListRow")
	public static class OrdersFrontRightsLogListRowDoc {

		@Schema(description = "权益 ID", example = "1")
		public Long rights_id;

		@Schema(description = "用户 ID（可 null）", example = "101")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "门店 ID（**字符串**域原样）", example = "1")
		public String shop_id;

		@Schema(description = "权益标题", example = "洗车次卡")
		public String rights_name;

		@Schema(description = "消耗次数", example = "1")
		public Long consum_num;

		@Schema(description = "权益子标题（可 null）", example = "10 次")
		public String rights_subname;

		@Schema(description = "服务员", example = "张三")
		public String attendant;

		@Schema(description = "核销时间（e.end_time **字符串**域原样）", example = "2026-12-07 10:00:00")
		public String consum_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "核销员手机号（旧加密解密；失败回退原存储值；null → 空串）", example = "13800000000")
		public String salesperson_mobile;

		@Schema(description = "门店名称（shop_id 查 wx_shops；查无/异常 → 空串）", example = "示例门店")
		public String store_name;
	}

	/** 早退空形态：claims.user_id 宽松 falsy。 */
	@Schema(name = "OrdersFrontRightsLogListEarlyEmptyEnvelope", description = "核销记录早退信封（user_id falsy，data 恒 {list:[],total_count:[]}）")
	public static class OrdersFrontRightsLogListEarlyEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "早退空数据（恒 2 键，total_count 为**空数组**非数字）")
		public OrdersFrontRightsLogListEarlyEmptyDataDoc data;
	}

	@Schema(name = "OrdersFrontRightsLogListEarlyEmptyData")
	public static class OrdersFrontRightsLogListEarlyEmptyDataDoc {

		@Schema(description = "恒 [] 空数组", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 [] 空数组（非数字）", example = "[]")
		public List<Object> total_count;
	}
}