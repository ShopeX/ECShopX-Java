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
 * 仅 OpenAPI 文档；部门成员列表行（企微 user/list（department_id&fetch_child=0）userlist 行透传 + 追加 id）。
 * 固定可证键：userid（企微成员账号）、**id（恒追加，与 userid 同值重复键，代码原样）**。其余键（name/department 等）企微定义原样透传，仓库无处理代码不在此枚举。
 */
@Schema(name = "WorkWechatReportUserRow")
public class WorkWechatReportUserRowDoc {

	@Schema(description = "企微成员 userid（透传）", example = "WangWu")
	public String userid;

	@Schema(description = "成员 id（恒追加，与 userid 同值重复键，代码原样）", example = "WangWu")
	public Object id;
}
