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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现业务失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code dingoStyleError(msg, embedded ?? 422)} → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（按校验顺序）：
 * <ol>
 *   <li>缺少参数 —— claims 视图 open_id / wxapp_appid 为 null（控制器）</li>
 *   <li>佣金提现最少为1元 —— money &lt; 100 分（控制器）</li>
 *   <li>佣金单次最多提现800元 —— pay_type=wechat 且 money &gt; 80000 分（控制器）</li>
 *   <li>请先完成实名认证 / 请绑定提现银行卡 —— pay_type=hfpay 前置校验（控制器）</li>
 *   <li>不是推广员，不可以申请 / 推广员已被商家禁用，请联系商家（服务）</li>
 *   <li>请先设置提现支付宝账号 —— pay_type=alipay 且推广员支付宝信息缺失（服务）</li>
 *   <li>最少申请提现{元}元 —— 低于配置 limit_rebate 门槛（服务，文案含动态金额）</li>
 *   <li>申请提现金额额度超出限制 —— 可提现额度为 0 或不足（服务，事务回滚）</li>
 *   <li>系统错误 / 异常原文 —— 事务内非 ResourceException 兜底（服务）</li>
 * </ol>
 */
@Schema(
		name = "PopularizeFrontCashWithdrawalApplyBizFailEnvelope",
		description = "佣金提现业务失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontCashWithdrawalApplyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontCashWithdrawalApplyBizFailDataDoc data;

	@Schema(name = "PopularizeFrontCashWithdrawalApplyBizFailData")
	public static class PopularizeFrontCashWithdrawalApplyBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "申请提现金额额度超出限制")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}