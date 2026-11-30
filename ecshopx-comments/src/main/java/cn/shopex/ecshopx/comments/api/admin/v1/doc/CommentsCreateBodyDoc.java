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

package cn.shopex.ecshopx.comments.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建评论请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommentsController.createComment}（mergeInputLikeFlexibleResolver：JSON 时
 * query 参数与 body 合并、**body 同名键优先**；非 JSON 仅取 body/参数 Map）→
 * {@code CommentsCreateRequestGate.validateBeforeCreate} → {@code ShopCommentCreateService.create}。
 * company_id/operator_type 被 JWT 覆盖忽略；distributor_id 仅用于权限门禁校验，不落库。
 */
@Schema(
		name = "CommentsCreateBody",
		description =
				"创建评论请求体（6 个被读取键；user_id/pics/content 必填；JSON 时同名 query 与 body 等价、body 优先；"
						+ "company_id/operator_type 入参被 JWT 覆盖）")
public class CommentsCreateBodyDoc {

	@Schema(
			description = "用户 id（trim 后非空，否则「缺少必填字段: user_id」；字符串落库）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "5")
	public String user_id;

	@Schema(
			description =
					"评论内容（UTF-8 字节数须 ≥15 否则「评论内容必须大于5个汉字或15个字母！」（HTTP 200+422）、"
							+ "≤15000 否则「评论内容不超过500个汉字！」；**库列 varchar(2000)**，超长以库约束为准）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "这条评论用于演示创建接口的最小长度要求。")
	public String content;

	@Schema(
			description =
					"评论图片（**键必须出现**，否则「缺少必填字段: pics」；数组或 JSON 数组字符串；"
							+ "null/非法解析按 []；最多 3 个元素否则「最多添加三张评论图片！」HTTP 200+422；"
							+ "元素为图片 URL，序列化 JSON 落库）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"https://cdn.example.com/comment/1.jpg\"]")
	public List<Object> pics;

	@Schema(description = "店铺 id（可选；非空字符串原样落库，缺失/空白按 \"0\"）", example = "0")
	public String shop_id;

	@Schema(description = "评论来源（可选；非空才落库；常见取值 wechat 微信 / ali 支付宝）", example = "wechat")
	public String source;

	@Schema(
			description =
					"店铺 id 权限校验（可选；**不落库**：distributor JWT 须在 JWT distributor_ids 内、"
							+ "staff 带店铺授权时须在其授权集合内，否则「您没有权限管理此店铺」HTTP 200+403；"
							+ "≤0/非数字跳过校验）",
			example = "12")
	public Object distributor_id;
}