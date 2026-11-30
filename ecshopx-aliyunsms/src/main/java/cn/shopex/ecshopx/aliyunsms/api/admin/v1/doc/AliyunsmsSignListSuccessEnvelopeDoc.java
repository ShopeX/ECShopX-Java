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
 * 仅 OpenAPI 文档；签名列表成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AliyunsmsSignListService.getList}：data 固定 total_count + list；
 * 行 8 固定键（created 倒序）+ 条件多语言键 sign_name_lang/remark_lang/reason_lang）。
 */
@Schema(name = "AliyunsmsSignListSuccessEnvelope")
public class AliyunsmsSignListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果")
	public AliyunsmsSignListDataDoc data;

	@Schema(name = "AliyunsmsSignListData")
	public static class AliyunsmsSignListDataDoc {

		@Schema(description = "匹配总数（分页 count）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = AliyunsmsSignListRowDoc.class),
				arraySchema = @Schema(description = "签名列表（当前页，created 倒序）；无匹配为 []"))
		public List<AliyunsmsSignListRowDoc> list;
	}

	/** 签名列表行（8 固定键 + 条件多语言键）。 */
	@Schema(name = "AliyunsmsSignListRow", description = "签名列表行（8 固定键 + 条件多语言键）")
	public static class AliyunsmsSignListRowDoc {

		@Schema(description = "签名 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "签名名称（多语言命中时被译文覆盖）", example = "示例签名")
		public String sign_name;

		@Schema(description = "签名来源（库值字符串 0~5）", nullable = true, example = "0")
		public String sign_source;

		@Schema(description = "申请说明（多语言命中时被译文覆盖）", nullable = true, example = "用于会员注册验证码短信")
		public String remark;

		@Schema(description = "审核备注（列表原样含空串，不做详情的空串归 null；多语言命中时被译文覆盖）", nullable = true)
		public String reason;

		@Schema(description = "审核状态：0 审核中 / 1 审核通过 / 2 审核失败", example = "1")
		public String status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(
				description = "签名名称多语言（条件键：{语言标签:译文} 单键对象；译文空/\"0\" 不出现）",
				example = "{\"zh-CN\":\"示例签名\"}")
		public Object sign_name_lang;

		@Schema(description = "申请说明多语言（条件键，同上）", example = "{\"zh-CN\":\"用于会员注册验证码短信\"}")
		public Object remark_lang;

		@Schema(description = "审核备注多语言（条件键：译文 trim 后非空非\"0\"才出现，空串译文归 null）", example = "{\"zh-CN\":\"审核通过\"}")
		public Object reason_lang;
	}
}