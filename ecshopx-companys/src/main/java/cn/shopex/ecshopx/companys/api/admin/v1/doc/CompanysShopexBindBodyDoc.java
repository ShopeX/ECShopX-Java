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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；Shopex 账号绑定请求体（2 键），对应
 * {@code ShopexBindController.bind} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后由 {@code ShopexAdminBindService.bindForAdminOperator} 读取的 username/password（trim）。
 * query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 */
@Schema(
		name = "CompanysShopexBindBody",
		description = "Shopex 账号绑定请求体（2 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysShopexBindBodyDoc {

	@Schema(description = "Shopex 账号（Prism 密码模式用户名；trim 后空白报「请填写 Shopex 账号与密码」）", example = "shopex_admin")
	public String username;

	@Schema(description = "Shopex 密码（Prism 密码模式；trim 后空白报「请填写 Shopex 账号与密码」）", example = "ShopexPwd123")
	public String password;
}