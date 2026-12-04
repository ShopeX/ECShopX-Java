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
 * 仅 OpenAPI 文档；通知模板关闭成功 data（恒 1 键 disabled="true"，**请求参数回显非 DB 行**；走保存端点部分更新分支）。
 */
@Schema(name = "WorkWechatMsgTemplateCloseData")
public class WorkWechatMsgTemplateCloseDataDoc {

	@Schema(description = "关闭标记回显，固定字符串 true", example = "true")
	public String disabled;
}
