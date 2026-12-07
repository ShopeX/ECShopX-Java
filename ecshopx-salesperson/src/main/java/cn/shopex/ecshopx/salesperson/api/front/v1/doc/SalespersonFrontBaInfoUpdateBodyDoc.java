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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新导购敏感信息请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道按 Content-Type 分叉**（{@code ShopSalespersonFrontRequestMerge}）：
 * 含 application/json → query/form 后 {@code putAll(body)}（**body 覆盖同名 query**）；
 * 其他 Content-Type → **只用 body**。
 *
 * <p>**只读 avatar / qrcode / mobile 三个键**，且**按「键是否存在」而非「值是否有效」判定写入**：
 * <ul>
 *   <li>三者 trim 后**全为空白** → 嵌入 422「没有要更新的信息」；</li>
 *   <li>**只有 qrcode 有值时不写库**（qrcode 不是可写列），直接回读当前行返回；</li>
 *   <li>avatar / mobile **键存在即写入**（值为 null → 写空串；mobile 加密后落库）。</li>
 * </ul>
 *
 * <p>导购身份取自 {@code @QywxSalespersonAuth} 解析出的 salesperson_id，**入参无法指定他人**。
 */
@Schema(
		name = "SalespersonFrontBaInfoUpdateBody",
		description = "更新导购敏感信息请求体（avatar/qrcode/mobile 三键；qrcode 只参与校验不落库）")
public class SalespersonFrontBaInfoUpdateBodyDoc {

	@Schema(
			description = "头像 URL（**键存在即写入**，null → 空串；trim 后参与「是否有更新」判定）",
			example = "https://cdn.example.com/a.jpg")
	public Object avatar;

	@Schema(
			description = "二维码 URL（**只参与「是否有更新」判定，不是可写列**；"
					+ "仅传该键时不会写库，直接返回当前行）",
			example = "https://cdn.example.com/qr.jpg")
	public Object qrcode;

	@Schema(
			description = "手机号（**键存在即写入**，null → 空串；**加密后落库**，响应中解密回显）",
			example = "13800000000")
	public Object mobile;
}