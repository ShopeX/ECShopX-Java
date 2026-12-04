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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公司物流列表 data（恒 2 键）。**无分页**（logistics 全表合并关联；front 路径 corpName/status 恒 null 不筛选）。
 */
@Schema(name = "CompanysLogisticsListData")
public class CompanysLogisticsListDataDoc {

	@Schema(description = "总数（logistics 全表计数）", example = "1")
	public Long total_count;

	@Schema(description = "物流行数组（见 CompanysLogisticsListRow）")
	public java.util.List<CompanysLogisticsListRowDoc> list;
}
