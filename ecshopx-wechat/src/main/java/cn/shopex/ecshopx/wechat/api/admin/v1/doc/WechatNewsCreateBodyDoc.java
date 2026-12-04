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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建图文请求体（@FlexibleBody(required=false) JsonNode，**根对象含 body 键**）。
 * 根 null → 422「请填写图文参数」；根非对象 → 422「当前账号未绑定公众号，请先绑定公众号」（**复用文案，代码原样**）。
 * body：须非空数组（缺失/null/空串/「0」/0/false/空数组/非数组 → 422「请填写图文参数」）；元素须对象；**最多 8 篇**（≥9 → 422「最多添加8个图文」）。
 * 副作用：微信 add_news（articles 7 键归一化推送）。
 */
@Schema(name = "WechatNewsCreateBody")
public class WechatNewsCreateBodyDoc {

	@Schema(description = "图文文章数组（必填非空，1..8 篇；元素对象）", requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<WechatNewsCreateArticleDoc> body;
}
