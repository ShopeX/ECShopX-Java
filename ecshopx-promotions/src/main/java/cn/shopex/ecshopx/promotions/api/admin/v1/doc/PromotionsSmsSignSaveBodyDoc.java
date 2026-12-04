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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置短信签名请求体（@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。仅读取 sign 键（Object.toString **不 trim** 落库）。
 */
@Schema(name = "PromotionsSmsSignSaveBody")
public class PromotionsSmsSignSaveBodyDoc {

	@Schema(description = "签名文本（**必填**；trim+URL 解码后 **3～20 字**（codePoint 计数）否则嵌入 400「签名长度为3到20字」；"
			+ "小写包含 天猫/tmall/淘宝/taobao/1号店/易迅/京东/亚马逊/test/测试 → 400「非法签名」；同时含【和】→ 400「签名中含有非法字符」；"
			+ "落库原样（发送时服务端包裹【】）；shopex_uid 取 passport_uid 可 parse 才写，否则匹配/写入 NULL 行）",
			example = "示例商城", requiredMode = Schema.RequiredMode.REQUIRED)
	public String sign;
}
