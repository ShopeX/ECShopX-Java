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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新售后备注请求体（{@code AftersalesService.updateRemark} 实际消费的 2 键）。
 * JSON body 与 query/form 双通道合并（body 优先）。company_id/operator 身份取自 Operator JWT。
 */
@Schema(name = "AftersalesRemarkUpdateBody", description = "更新售后备注入参（2 键；query/form 与 JSON body 等价合并，body 优先）")
public class AftersalesRemarkUpdateBodyDoc {

	@Schema(
			description = "售后单号（必填；缺失/空/\"0\" 报「售后单号必填」；查无报「未查询到更新数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "202311270000001")
	public Object aftersales_bn;

	@Schema(
			description =
					"店铺备注（可选；写入 distributor_remark 并刷新 update_time。键缺失或值为 null 时不写库仅回读；"
							+ "空串会清空备注。Unicode 码点数 >150 报「字数请不要超过150个！」）",
			example = "已与客户电话确认")
	public String remark;
}