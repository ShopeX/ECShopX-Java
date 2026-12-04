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
 * 仅 OpenAPI 文档；企业微信通讯录部门树节点（企微 department/list 行透传 + makeTree 组树）。
 * 固定可证键：id（组树主键）、parentid（父部门 id，找不到父 → 根节点）；**children 条件键**（有子部门才出现，元素同构，防自引用用 ref）。
 * 其余键（name/name_en/order 等）由企微 department/list 定义原样透传，仓库无处理代码不在此枚举。
 */
@Schema(name = "WorkWechatReportDeptNode")
public class WorkWechatReportDeptNodeDoc {

	@Schema(description = "部门 id（组树主键；企微透传）", example = "1")
	public Object id;

	@Schema(description = "父部门 id（企微透传；无匹配父 → 根节点）", example = "0")
	public Object parentid;

	@io.swagger.v3.oas.annotations.media.ArraySchema(
			schema = @Schema(ref = "#/components/schemas/WorkWechatReportDeptNode"),
			arraySchema = @Schema(description = "子部门（条件键：有子才出现；元素同构）"))
	public java.util.List<Object> children;
}
