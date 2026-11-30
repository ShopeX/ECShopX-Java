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
 * 仅 OpenAPI 文档；储值统计首页成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * RechargeController:633）。data 恒 3 键（{@code DepositCountIndexReadService.getDepositCountIndex}:40-49）：
 * shopDepositTotal/rechargeDayTotal/consumeDayTotal，均取自 Redis hash（Asia/Shanghai 当日），
 * 值为 String.valueOf(存储值) 或 null（字段缺失）。
 */
@Schema(name = "DepositCountIndexSuccessEnvelope")
public class DepositCountIndexSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "储值统计（恒 3 键）")
	public DepositCountIndexDataDoc data;

	@Schema(name = "DepositCountIndexData")
	public static class DepositCountIndexDataDoc {

		@Schema(description = "店铺储值总额（Redis shopDepositTotal，String 或 null）", example = "1000.00")
		public String shopDepositTotal;

		@Schema(description = "当日充值总额（Redis dayRechargeTotal+日期，String 或 null）", example = "100.00")
		public String rechargeDayTotal;

		@Schema(description = "当日消费总额（Redis dayConsumeTotal+日期，String 或 null）", example = "50.00")
		public String consumeDayTotal;
	}
}