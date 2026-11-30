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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；场景列表成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AliyunsmsSceneListService.getList}：data 固定 total_count + list；
 * 行 5 键，template_type 已映射中文显示值，itemList 为实例数组）。
 */
@Schema(name = "AliyunsmsSceneListSuccessEnvelope")
public class AliyunsmsSceneListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果")
	public AliyunsmsSceneListDataDoc data;

	@Schema(name = "AliyunsmsSceneListData")
	public static class AliyunsmsSceneListDataDoc {

		@Schema(description = "匹配总数（分页 count）", example = "20")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = AliyunsmsSceneListRowDoc.class),
				arraySchema = @Schema(description = "场景列表（当前页，库默认顺序）；无匹配为 []"))
		public List<AliyunsmsSceneListRowDoc> list;
	}

	/** 场景列表行（5 键）。 */
	@Schema(name = "AliyunsmsSceneListRow", description = "场景列表行（5 键，含实例数组）")
	public static class AliyunsmsSceneListRowDoc {

		@Schema(description = "场景 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "场景名称", example = "短信验证码")
		public String scene_name;

		@Schema(
				description = "短信类型显示值：库值 0/1/2 映射为 验证码/短信通知/推广短信；其他值（如 3）原样返回",
				example = "验证码")
		public String template_type;

		@ArraySchema(
				schema = @Schema(implementation = AliyunsmsSceneItemRowDoc.class),
				arraySchema =
						@Schema(
								description =
										"场景短信实例数组（5 键；跨本页场景合计最多前 100 条按 scene_id 分组，无实例为 []）"))
		public List<AliyunsmsSceneItemRowDoc> itemList;
	}
}