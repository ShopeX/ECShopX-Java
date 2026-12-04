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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；同步部门到店铺 department_id JSON 数组元素（企微部门对象）。
 * id：必填正整数（Number 或整数串；缺失/≤0/非整数 → 400「部门 id 无效」）；parentid/order：整数宽松解析（新建店铺时拼合成占位 mobile "{id}-{parentid}-{order}"）；name：店铺名（null → 空串）。其余键忽略。
 */
@Schema(name = "WorkWechatSyncDistributorDept")
public class WorkWechatSyncDistributorDeptDoc {

	@Schema(description = "企微部门 id（必填正整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
	public Object id;

	@Schema(description = "父部门 id（新建时拼占位 mobile）", example = "1")
	public Object parentid;

	@Schema(description = "排序（新建时拼占位 mobile）", example = "100")
	public Object order;

	@Schema(description = "店铺名（部门名；null → 空串）", example = "示例门店")
	public Object name;
}
