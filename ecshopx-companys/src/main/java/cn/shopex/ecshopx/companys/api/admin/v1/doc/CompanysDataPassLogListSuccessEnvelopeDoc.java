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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；敏感数据日志成功信封，对应
 * {@code ApiResult.ok(OperatorDataPassLogQueryService.listDataPassLog(...))}：
 * data={total_count,list:[行 7 键]}；create_time 倒序；content=登录名+查看了+会员标识+页面名。
 */
@Schema(name = "CompanysDataPassLogListSuccessEnvelope")
public class CompanysDataPassLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CompanysDataPassLogListDataDoc data;

	@Schema(name = "CompanysDataPassLogListData")
	public static class CompanysDataPassLogListDataDoc {

		@Schema(description = "匹配总数（分页 COUNT）", example = "8")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = CompanysDataPassLogRowDoc.class),
				arraySchema = @Schema(description = "日志行（7 键；create_time 倒序；无匹配为 []，此时不校验操作员存在）"))
		public List<CompanysDataPassLogRowDoc> list;
	}

	/** 行字段证据：{@code OperatorDataPassLogQueryService.listDataPassLog}（7 键）；列语义见 {@code OperatorDataPassLog} 实体。 */
	@Schema(name = "CompanysDataPassLogRow", description = "敏感数据访问日志行（7 键）")
	public static class CompanysDataPassLogRowDoc {

		@Schema(description = "日志 id", example = "20")
		public Long log_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "访问者操作员 id", example = "3")
		public Integer operator_id;

		@Schema(description = "访问时间（Unix 秒；倒序排序键）", example = "1700086400")
		public Integer create_time;

		@Schema(description = "路由别名（如 order.list.get；空串映射「推广员详情」）", example = "order.info.get")
		public String path;

		@Schema(description = "完整访问 URL（含 query；写入时记录）", example = "https://shop.example.com/api/v1/order/123?user_id=5")
		public String url;

		@Schema(
				description = "日志文案（登录名+「查看了」+会员标识（URL user_id 经 Kaquan Port 构建，无/非法为空）"
						+ "+页面名（path 中文映射表，未映射原样））",
				example = "staff01查看了订单详情")
		public String content;
	}
}