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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现申请业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：提现金额不能少于1元 / 单次提现金额不能超过800元 / 店铺无效（三种走 MessageSource 多语言，中文缺省）/ **最低提现金额为{X}元**（basic_config.limit_rebate 动态，X 元 2 位 DOWN stripTrailingZeros 前 toPlainString）/ 申请提现金额额度超出限制（Redis 可提现佣金扣减后 <0 回滚）/ 系统错误，请稍后再试（事务内其余 RuntimeException 归一）。
 */
@Schema(name = "DistributionCashWithdrawalApplyBizFailData")
public class DistributionCashWithdrawalApplyBizFailDataDoc {

	@Schema(description = "错误文案（五种固定/多语言 + 最低金额动态）", example = "提现金额不能少于1元")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
