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
 * 仅 OpenAPI 文档；修改账号状态请求体（2 键，均必填），对应
 * {@code OperatorsController.changeOperatorStatus} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后实际读取的全部 key（{@code parseRequiredIsDisableInt} / {@code parseRequiredOperatorId}）。
 * query 与 JSON body 双通道，同名键 body 覆盖 query。
 * {@code @FlexibleBody} required=true：JSON 通道空体报「请求体不能为空」（不看 query）；
 * 非法 JSON 落全局兜底 500；非 JSON 通道 query 参数可充当 body（FlexibleHttpServletParameterMap）。
 */
@Schema(
		name = "CompanysOperatorChangeStatusBody",
		description = "修改账号状态请求体（2 键均必填；query 与 body 双通道等价合并，同名键 body 优先）")
public class CompanysOperatorChangeStatusBodyDoc {

	@Schema(
			description =
					"目标账号 ID（必填，≥1）。Number 取 longValue（小数截断）或字符串 trim 后解析；"
							+ "缺失/<1/非数值报「账号id不能为空」；与当前 JWT operator_id 相同报「不能操作本人禁用状态」；"
							+ "无匹配行报「未查询到更新数据」",
			example = "2",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Long operator_id;

	@Schema(
			description =
					"禁用状态（必填，仅 0/1：1=禁用，0=启用）。Number 取 longValue 后仅接受 0/1，字符串 trim 后仅接受"
							+ " \"0\"/\"1\"；Boolean/缺失/空串/其他值均报「状态不能为空」。"
							+ "禁用 self_delivery_staff 且其有未完成配送订单时报"
							+ "「该配送员还有未配置完的订单，所有订单配送员后可禁用！」",
			example = "1",
			allowableValues = {"0", "1"},
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer is_disable;
}