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
 * 仅 OpenAPI 文档；扫码核销请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * code 必填（空白 → controller Resource 422 code参数必填；service BadRequest 同文案 → **类级 DINGO_400 嵌入 400**，理论不可达）。
 */
@Schema(name = "CommunityQrWriteoffBody")
public class CommunityQrWriteoffBodyDoc {

	@Schema(description = "核销码（必填；Redis orderziticode:{code} → order_id；前 6 位前导数字须等于订单 ziti_code）", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456abcdef")
	public String code;
}
