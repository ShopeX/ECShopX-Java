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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * 仅 OpenAPI 文档；申请提现请求体，镜像运行时 DTO {@code WithdrawApplyBody}
 * （{@code @FlexibleBody WithdrawApplyBody}，必填；3 个 @JsonProperty 键均业务必填）。
 * 证据：{@code WithdrawController.apply} → {@code WithdrawApplyService.applyWithdraw}
 * （PhaseA 校验 → 汇付 id 解析 → 余额校验 → bspay_withdraw_apply 插入 status=0）。
 */
@Schema(
		name = "BsPayWithdrawApplyBody",
		description = "申请提现请求体（3 键均必填；JSON 与表单/同名 query 等价；DTO 绑定，未知键导致解析失败）")
public class BsPayWithdrawApplyBodyDoc {

	@Schema(
			description =
					"提现金额（元；BigDecimal，数字或数字字符串；必填且 ≥0.01，否则「提现金额必填且必须大于0.01元」；"
							+ "×100 向下取整存分，超 int 上限报「可提现余额不足」；不得超过有效可提余额"
							+ "=max(0, 分账手续费合计−已成功提现−处理中提现)，否则「可提现余额不足」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100.00")
	public BigDecimal amount;

	@Schema(
			description = "提现类型（trim 后必须为 T1，否则「提现类型必填且只能为T1」；当前仅支持 T1）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "T1")
	public String withdraw_type;

	@Schema(
			description =
					"发票文件 URL（必填；trim 后须为带 host 的 http/https 绝对 URL，"
							+ "否则「发票文件URL必填且必须是有效的URL地址」；原样 trim 落库 invoice_file）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://cdn.example.com/invoice/20261128-0001.pdf")
	public String invoice_url;
}