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
 * 仅 OpenAPI 文档；订单备注请求体（OrderController.updateRemarks:2915-2935，merged=query/form+body，body 覆盖；
 * order_id/company_id/operator_type/operator_id 被控制器强制覆写，不接受客户端值）。仅读 2 键：
 * remark（AdminOrderUpdateRemarksService:60-63——String.valueOf trim；**码点数 >150 → 422「字数请不要超过150个！」**；
 * 非商家备注且空白 → 422「订单备注必填」）；
 * is_distribution（parseStrictDistributionFlag:143-161——**仅布尔 true / 数字 1 / 字符串 \"true\"（忽略大小写）/\"1\"** → 商家备注
 * distributor_remark，其余 → 平台备注 remark）。
 */
@Schema(name = "OrdersRemarksUpdateBody")
public class OrdersRemarksUpdateBodyDoc {

	@Schema(
			description = "备注内容（trim；**码点 ≤150**，超长 → 422「字数请不要超过150个！」；is_distribution 非真值时**必填非空**，否则 422「订单备注必填」；商家备注允许空串清空）",
			example = "尽快发货")
	public Object remark;

	@Schema(
			description = "是否商家备注（可选；**仅 true/1/\"true\"/\"1\"** → 更新 distributor_remark；其余（含缺省）→ 更新平台 remark）",
			example = "false")
	public Object is_distribution;
}