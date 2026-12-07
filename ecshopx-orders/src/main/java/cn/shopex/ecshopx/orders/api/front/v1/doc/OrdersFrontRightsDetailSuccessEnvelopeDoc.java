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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；H5 权益详情成功信封（标准 ApiResult，front RightsController.getRightsDetail）。
 * 证据：RightsFrontWxappGetRightsDetailService.getRightsDetail → RightsTimesCardRowFactory.toWxappRightsDetailRow:84-127 ——
 * data 基础 **20 键** + server_time = 21 键；**total_surplus_num 条件键**（is_not_limit_num=2 限次 → 剩余；=1 不限次 → -1；
 * 其余值不输出）。can_reservation 为**布尔**（区别于列表 0/1）；order_id 域 Long 原样（可 null）。
 * is_valid：end_time null/0/≥now → true；限次(2)剩余≤0 → false。
 * **归属校验在解密组装前**：company 不符/user_id≤0/非本人 → 422 获取权益信息有误，请确认权益 ID。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "OrdersFrontRightsDetailSuccessEnvelope")
public class OrdersFrontRightsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "权益详情（21 键 + 条件 total_surplus_num）")
	public OrdersFrontRightsDetailDataDoc data;

	@Schema(name = "OrdersFrontRightsDetailData")
	public static class OrdersFrontRightsDetailDataDoc {

		@Schema(description = "权益自增 ID", example = "1")
		public Long rights_id;

		@Schema(description = "用户 ID", example = "101")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否可预约（**布尔**，区别于列表 0/1）", example = "true")
		public Boolean can_reservation;

		@Schema(description = "权益名称", example = "洗车次卡")
		public String rights_name;

		@Schema(description = "权益副名称", example = "10 次")
		public String rights_subname;

		@Schema(description = "总次数（null → 0）", example = "10")
		public Long total_num;

		@Schema(description = "已消费次数（null → 0）", example = "2")
		public Long total_consum_num;

		@Schema(description = "不限次标记（1 不限次 / 2 限次；域原样可 null）", example = "2")
		public Integer is_not_limit_num;

		@Schema(description = "权益状态（域原样）", example = "normal")
		public String status;

		@Schema(description = "生效时间（Unix 秒；可 null）", example = "1765000000")
		public Integer start_time;

		@Schema(description = "到期时间（Unix 秒；null/0 视为未设限）", example = "1795000000")
		public Integer end_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1765000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765000000")
		public Integer updated;

		@Schema(description = "订单号（域 Long 原样；可 null）", example = "202612070001")
		public Long order_id;

		@Schema(description = "权益来源", example = "order")
		public String rights_from;

		@Schema(description = "操作说明（可 null）", example = "")
		public String operator_desc;

		@Schema(description = "标签信息（存储 JSON 解码；空白/失败 → []）", example = "[]")
		public List<Map<String, Object>> label_infos;

		@Schema(description = "是否有效（end_time null/0/≥now；限次剩余≤0 → false）", example = "true")
		public Boolean is_valid;

		@Schema(
				description = "剩余次数（**条件键**：is_not_limit_num=2 → total_num−total_consum_num；=1 → -1；其余值不输出）",
				example = "8")
		public Long total_surplus_num;

		@Schema(description = "服务端当前时间（Unix 秒）", example = "1765123200")
		public Long server_time;
	}
}