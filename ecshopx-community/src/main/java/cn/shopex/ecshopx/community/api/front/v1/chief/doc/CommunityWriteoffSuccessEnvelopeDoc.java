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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；自助核销成功信封（标准 ApiResult）。类级 @FrontAuth + DINGO/DINGO_400/unauthorized=true。
 * 副作用（事务）：订单/订单行状态推进 DONE + 售后窗口重算 + 过程日志「会员自提核销成功」+ 提交后 ERP/trade 同步 dispatch。
 */
@Schema(name = "CommunityWriteoffSuccessEnvelope")
public class CommunityWriteoffSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "核销后订单行（125 键；见 CommunityWriteoffOrderData）")
	public CommunityWriteoffOrderDataDoc data;
}
