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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；兑换积分业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：商户ID必填 / 用户ID必填（claims 缺陷）/ 储值金额不足请充值（money>余额）/ {积分名}支付未开启（**动态前缀**：积分规则 name，缺省「积分」，PointMemberMoneyToPointService:38-42）/ 余额不足，支付失败（consume 二次校验）/ 支付失败（consume 其余异常归一，DepositTradeConsumeService:103-110）。
 */
@Schema(name = "DepositToPointBizFailData")
public class DepositToPointBizFailDataDoc {

	@Schema(description = "错误文案（五种固定 + 积分名动态前缀）", example = "储值金额不足请充值")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
