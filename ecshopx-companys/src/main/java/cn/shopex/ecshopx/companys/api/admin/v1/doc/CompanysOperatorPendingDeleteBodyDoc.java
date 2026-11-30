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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；管理员挂单数据删除请求体（1 键），对应
 * {@code OperatorPendingOrderController.delPendingData} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后读取的 pending_id。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 * 弱类型解析：null/Boolean false/空集合/Number≤0/字符串空白・"0" → 「缺少挂单ID」（422）；
 * 非数值字符串 → -1 占位（删除条件不命中任何行，仍返回 status=true）；正整数 → 按 ID 删除。
 */
@Schema(
		name = "CompanysOperatorPendingDeleteBody",
		description = "管理员挂单删除请求体（1 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysOperatorPendingDeleteBodyDoc {

	@Schema(
			description =
					"挂单 ID（弱类型）：正整数按 company_id+operator_id+pending_id 删除；"
							+ "null/false/空集合/≤0/空白/\"0\" 报「缺少挂单ID」；非数值字符串归 -1 占位（不命中，仍成功）",
			example = "1")
	public Long pending_id;
}