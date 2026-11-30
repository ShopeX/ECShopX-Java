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

/**
 * 仅 OpenAPI 文档；更新评论请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommentsController.updateComment} → {@code ShopCommentUpdateService.update}：
 * 仅读取 is_stick/is_hide 两键（键出现且非 null 才生效）；distributor_id 仅门禁校验不落库；
 * company_id/operator_type 被 JWT 覆盖忽略。两键均缺省时不写库、原样返回当前评论。
 */
@Schema(
		name = "CommentsUpdateBody",
		description =
				"更新评论请求体（3 个被读取键，均可选；is_stick/is_hide 均缺省=no-op 返回现值；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommentsUpdateBodyDoc {

	@Schema(
			description =
					"是否置顶（键出现且非 null 才更新 stuck；宽松布尔：**仅 true 或字符串 \"true\"（trim）为 true**，"
							+ "其余一律 false）",
			example = "true")
	public Object is_stick;

	@Schema(
			description = "是否隐藏（键出现且非 null 才更新 hid；宽松布尔规则同 is_stick）",
			example = "false")
	public Object is_hide;

	@Schema(
			description =
					"店铺 id 权限校验（可选；**不落库**：distributor JWT 须在 JWT distributor_ids 内、"
							+ "staff 带店铺授权时须在其授权集合内，否则「您没有权限管理此店铺」HTTP 200+403）",
			example = "12")
	public Object distributor_id;
}