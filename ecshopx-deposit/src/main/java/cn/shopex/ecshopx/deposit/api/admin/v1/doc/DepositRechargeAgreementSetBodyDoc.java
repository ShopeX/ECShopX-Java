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

package cn.shopex.ecshopx.deposit.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置储值协议请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code RechargeController.setRechargeAgreement} + {@code DepositAdminFlexibleInputMerge.merge}
 * （application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body）。
 * 仅读 content 键（可选；null → null，String 原样，其他 → String.valueOf）；
 * {@code RechargeAgreementWriteService.setAgreement} 按 company_id upsert（存在更新、不存在插入），无校验异常。
 */
@Schema(
		name = "DepositRechargeAgreementSetBody",
		description = "设置储值协议请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DepositRechargeAgreementSetBodyDoc {

	@Schema(description = "协议内容（可选；null → null，String 原样，其他标量 → String.valueOf；按 company_id upsert）",
			example = "储值协议条款...")
	public Object content;
}