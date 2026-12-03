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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；指定顶级推广员请求体（PromoterController.addPromoter:114）。
 * mobile/user_id：**query 非空白优先，其次 body**（PromoterAddService:52-58：mobile 非空白 → 加密查会员〔查无 → 422
 * 「当前手机号还不是会员」〕；否则 user_id parseLong>0〔违规 → 422「参数错误」〕）。
 * **OEM 数云模式**（ecshopx.request-field.oem-shuyun=true）且配置 internalOpenIdentity 开启时：
 * identity_id 必填正整数（否则 422「推广员身份ID错误」）；白名单 7 键透传 changePromoter：
 * identity_id/promoter_name/regions_id/address/pid/pmobile/pname。非 OEM 模式 body 其余键忽略。
 */
@Schema(name = "PopularizePromoterAddBody")
public class PopularizePromoterAddBodyDoc {

	@Schema(description = "会员手机号（query 非空白优先；非空白 → 加密查会员，查无 → 嵌入 422「当前手机号还不是会员」；优先于 user_id）",
			example = "13800138000")
	public Object mobile;

	@Schema(description = "会员用户 ID（mobile 空白时使用；query 非空白优先；parseLong>0 否则嵌入 422「参数错误」）",
			example = "1")
	public Object user_id;

	@Schema(description = "【OEM 数云 + internalOpenIdentity 开启时必填】推广员身份 ID（正整数，否则嵌入 422「推广员身份ID错误」）",
			example = "1")
	public Object identity_id;

	@Schema(description = "【OEM 白名单】推广员姓名（透传写 promoter 行）", example = "")
	public Object promoter_name;

	@Schema(description = "【OEM 白名单】地区 ID（透传）", example = "")
	public Object regions_id;

	@Schema(description = "【OEM 白名单】地址（透传）", example = "")
	public Object address;

	@Schema(description = "【OEM 白名单】上级推广员 ID（透传；非本公司/非推广员 → 422「上级推广员信息错误」）", example = "0")
	public Object pid;

	@Schema(description = "【OEM 白名单】上级手机号（透传）", example = "")
	public Object pmobile;

	@Schema(description = "【OEM 白名单】上级姓名（透传）", example = "")
	public Object pname;
}