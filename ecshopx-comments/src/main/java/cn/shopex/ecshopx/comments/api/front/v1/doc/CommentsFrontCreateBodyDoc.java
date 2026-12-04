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


package cn.shopex.ecshopx.comments.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发表评论请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；否则仅 body；非法 JSON 不报错 → null）。
 * company_id/user_id 恒 JWT 覆盖（company_id 缺失/非数字/≤0 → 嵌入 400 code 411「无相关企业信息！」；user_id 空白/0 → 嵌入 400 code 411「成为会员才能评论！」）。
 * content 必填（缺失/null → 嵌入 400「content 必填」；UTF-8 字节 <15 → 422 评论内容必须大于5个汉字或15个字母！；>15000 → 422 评论内容不超过500个汉字！）。
 * pics 可选（缺省 []；数组或 JSON 字符串〔解析失败 → []〕；>3 → 422 最多添加三张评论图片！）；shop_id 可选（空白 → 0）；source 可选（非空白才落库）。
 */
@Schema(name = "CommentsFrontCreateBody")
public class CommentsFrontCreateBodyDoc {

	@Schema(description = "评论内容（必填；UTF-8 字节 15..15000）", requiredMode = Schema.RequiredMode.REQUIRED, example = "这件商品质量非常好，值得购买！")
	public String content;

	@Schema(description = "评论图片（可选；数组或 JSON 字符串；最多 3 张；缺省 []）", example = "[\"https://img.example.com/1.jpg\"]")
	public Object pics;

	@Schema(description = "门店 id（可选；空白 → 0）", example = "0")
	public Object shop_id;

	@Schema(description = "来源（可选；非空白才落库）")
	public Object source;
}
