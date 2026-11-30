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
 * 仅 OpenAPI 文档；场景精简列表成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AliyunsmsSceneSimpleListService.getSimpleList}：data 固定 total_count + list；
 * 行 3 键，id 升序全量不分页；template_type 为库值原样（不做中文映射）。
 * 产品模型场景白名单过滤后数量减少时报「场景数据不完整」而非静默裁剪）。
 */
@Schema(name = "AliyunsmsSceneSimpleListSuccessEnvelope")
public class AliyunsmsSceneSimpleListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "全量结果")
	public AliyunsmsSceneSimpleListDataDoc data;

	@Schema(name = "AliyunsmsSceneSimpleListData")
	public static class AliyunsmsSceneSimpleListDataDoc {

		@Schema(description = "匹配总数（count 查询；与 list 长度一致，白名单裁剪会报错而非返回不一致）", example = "2")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = AliyunsmsSceneSimpleRowDoc.class),
				arraySchema = @Schema(description = "场景精简列表（id 升序全量，不分页）；无匹配为 []"))
		public List<AliyunsmsSceneSimpleRowDoc> list;
	}

	/** 场景精简行（3 键）。 */
	@Schema(name = "AliyunsmsSceneSimpleRow", description = "场景精简行（3 键）")
	public static class AliyunsmsSceneSimpleRowDoc {

		@Schema(description = "场景 id", example = "1")
		public Long id;

		@Schema(description = "场景名称", example = "短信验证码")
		public String scene_name;

		@Schema(description = "短信类型（库值原样：0 验证码 / 1 短信通知 / 2 推广短信 / 3 国际/港澳台消息）", example = "0")
		public String template_type;
	}
}