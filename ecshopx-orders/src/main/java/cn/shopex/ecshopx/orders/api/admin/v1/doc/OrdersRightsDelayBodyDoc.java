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

/**
 * 仅 OpenAPI 文档；权益延期请求体（RightsController.delayRights:328-378，merged=query/form+body，body 覆盖）。3 键均必填：
 * rights_id（null/Number 0/空白/\"0\"/非数字 → **嵌入 412「权益id必填」**）；
 * delay_date（null/空白 → 412「请填写延期日期」；服务端解析：纯数字 epoch 秒 / yyyy-MM-dd〔Asia/Shanghai 零点〕/ ISO Instant；
 * **解析失败/超 int 静默归 0（1970-01-01，即置过期），不报错**）；
 * remark（trim 空白 → 412「请填写此次操作备注」）。
 */
@Schema(name = "OrdersRightsDelayBody")
public class OrdersRightsDelayBodyDoc {

	@Schema(description = "权益 ID（**必填**；null/0/空白/\"0\"/非数字 → 412「权益id必填」；查无 → 422「rights_id={id}的权益不存在」）", example = "1")
	public Object rights_id;

	@Schema(
			description = "延期日期（**必填**；epoch 秒字符串 / yyyy-MM-dd〔Asia/Shanghai 零点〕/ ISO Instant〔2024-01-01T00:00:00Z〕；"
					+ "**解析失败或超 int 静默归 0（1970，置过期）**）",
			example = "2024-12-31")
	public Object delay_date;

	@Schema(description = "操作备注（**必填**；trim 空白 → 412「请填写此次操作备注」；写入操作日志）", example = "客户申请延期")
	public Object remark;
}