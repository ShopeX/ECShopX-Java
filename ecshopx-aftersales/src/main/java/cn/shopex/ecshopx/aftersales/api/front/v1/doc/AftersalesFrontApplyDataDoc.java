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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请成功 data（恒 2 键 status=true、result=true）。
 * 副作用：按 num 拆单逐件事务落库（售后单/明细/订单联动/佣金），事务提交后有序发布 EVENT_TRADE_AFTERSALES + Saas ERP 事件（退换货）或 trade-refund fan-out（其他类型）等异步集成。
 */
@Schema(name = "AftersalesFrontApplyData")
public class AftersalesFrontApplyDataDoc {

	@Schema(description = "恒 true", example = "true")
	public Boolean status;

	@Schema(description = "恒 true", example = "true")
	public Boolean result;
}
