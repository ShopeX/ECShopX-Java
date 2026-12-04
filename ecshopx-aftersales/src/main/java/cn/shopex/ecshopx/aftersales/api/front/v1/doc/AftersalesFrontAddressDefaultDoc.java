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
 * 仅 OpenAPI 文档；默认回寄地址对象（aftersales_address 为 null/空/"0" 且 distributor_id>0 存在 is_default=1 地址行时替换）。
 */
@Schema(name = "AftersalesFrontAddressDefault")
public class AftersalesFrontAddressDefaultDoc {

	@Schema(description = "地址行 id", example = "1")
	public Long aftersales_address_id;

	@Schema(description = "地址（null → 空串）", example = "上海市某区某路 1 号")
	public String aftersales_address;

	@Schema(description = "联系人（null → 空串）", example = "售后部")
	public String aftersales_contact;

	@Schema(description = "手机号（null → 空串）", example = "13800138000")
	public String aftersales_mobile;

	@Schema(description = "恒 1（is_default=1 过滤）", example = "1")
	public Integer is_default;
}
