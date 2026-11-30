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
 * 仅 OpenAPI 文档；管理员购物车删除请求体（2 键，均可选），对应
 * {@code OperatorCartController.delCartData} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后实际读取的全部 key（{@code nullableTruthyCartFilterLong} 归一）。query 与 JSON body 双通道，
 * 同名键 body 覆盖 query；{@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 * 两键均缺省（归一为 null）时不追加过滤条件，清空当前操作员全部购物车行。
 */
@Schema(
		name = "CompanysOperatorCartDelBody",
		description =
				"管理员购物车删除请求体（2 键均可选；query 与 body 双通道等价合并，同名键 body 优先；"
						+ "body 可整体省略；两键均缺省=清空当前操作员购物车）")
public class CompanysOperatorCartDelBodyDoc {

	@Schema(
			description =
					"购物车行 ID 过滤（可选）。归一（nullableTruthyCartFilterLong）：缺失/null/Boolean（true 亦归 0）/"
							+ "空串/\"0\"/非数值/数值 0 → 不追加该维度条件；Number 取 longValue（小数截断）或数字字符串"
							+ " trim 后解析为 long。与 item_id 同时给出时 AND；删除始终限定 JWT company_id+operator_id，"
							+ "命中 0 行仍返回成功",
			example = "10")
	public Long cart_id;

	@Schema(
			description =
					"货品 ID 过滤（可选）。归一规则同 cart_id：缺失/null/Boolean/空串/\"0\"/非数值/数值 0 → 不追加该维度条件；"
							+ "否则解析为 long。两键均缺省时清空当前操作员全部购物车行",
			example = "1001")
	public Long item_id;
}