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
 * 仅 OpenAPI 文档；获取当前可用资源包列表成功信封，对应
 * {@code ApiResult.ok(CompanysResourcesListService.getResourceList(...))}：
 * data={total_count,list:[Resources 实体直序列化]}；expired_at 升序；无匹配 {total_count:0,list:[]}。
 * **行键为实体 camelCase**（服务直接返回实体列表，无 snake 映射；全局 Jackson 未配置命名策略）。
 */
@Schema(name = "CompanysResourcesListSuccessEnvelope")
public class CompanysResourcesListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CompanysResourcesListDataDoc data;

	@Schema(name = "CompanysResourcesListData")
	public static class CompanysResourcesListDataDoc {

		@Schema(description = "匹配总数（全量 COUNT，不受分页影响）", example = "2")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CompanysResourcesListRowDoc.class),
				arraySchema = @Schema(description = "资源包行（15 键 camelCase；expired_at 升序；无匹配为 []）"))
		public List<CompanysResourcesListRowDoc> list;
	}

	/** 行字段证据：{@code Resources} 实体（Lombok @Data 直序列化，键=Java 字段名 camelCase；列语义见 @MpField 注释）。 */
	@Schema(name = "CompanysResourcesListRow", description = "资源包行（实体直序列化 15 键，camelCase）")
	public static class CompanysResourcesListRowDoc {

		@Schema(description = "资源包 id", example = "10")
		public Long resourceId;

		@Schema(description = "资源包名称（如 {N}店版）", nullable = true, example = "1店版")
		public String resourceName;

		@Schema(description = "公司 id", example = "1")
		public Long companyId;

		@Schema(description = "企业 id", nullable = true, example = "")
		public String eid;

		@Schema(description = "ShopEx 通行证 uid", nullable = true, example = "10001")
		public String passportUid;

		@Schema(description = "资源门店数", nullable = true, example = "1")
		public Integer shopNum;

		@Schema(description = "可用门店数（left_shop_min/max 过滤对象）", nullable = true, example = "1")
		public Integer leftShopNum;

		@Schema(description = "资源来源：demo 开通试用 / purchased 购买 / gift 赠品", nullable = true, example = "purchased")
		public String source;

		@Schema(description = "可用天数", nullable = true, example = "365")
		public Integer availableDays;

		@Schema(description = "激活时间（Unix 秒）", nullable = true, example = "1700000000")
		public Long activeAt;

		@Schema(description = "过期时间（Unix 秒；升序排序键；is_valid/leftDays 过滤对象）", nullable = true, example = "1731536000")
		public Long expiredAt;

		@Schema(description = "激活码（加密串）", nullable = true, example = "a1B2c3D4e5F6g7H8")
		public String activeCode;

		@Schema(description = "在线开通工单号", nullable = true, example = "")
		public String issueId;

		@Schema(description = "商品 code", nullable = true, example = "")
		public String goodsCode;

		@Schema(description = "基础系统 code", nullable = true, example = "")
		public String productCode;
	}
}