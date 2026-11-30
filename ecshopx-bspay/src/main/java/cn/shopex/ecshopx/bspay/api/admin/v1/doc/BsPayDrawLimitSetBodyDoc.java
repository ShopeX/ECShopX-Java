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

/**
 * 仅 OpenAPI 文档；单键保存接口（bspay.sub_approve.draw_limit_set 别名复用）请求体（{@code @FlexibleBody(required=false) Map}，
 * 仅读取 draw_limit 键）。证据：{@code SubUserController.setDrawLimit} →
 * {@code BsPaySubMerchantDrawCashConfigService.setDrawLimit(long, Object)}。
 */
@Schema(
		name = "BsPayDrawLimitSetBody",
		description = "废弃单键保存请求体（仅取 body；可缺省=清空为 0；仅 draw_limit 键被读取）")
public class BsPayDrawLimitSetBodyDoc {

	@Schema(
			description =
					"全公司暂冻额度（元）；数字或数字字符串（null/空白按 0）；非数字报「暂冻金额参数错误」；"
							+ "×100 存 Redis 分",
			example = "100.00")
	public Object draw_limit;
}