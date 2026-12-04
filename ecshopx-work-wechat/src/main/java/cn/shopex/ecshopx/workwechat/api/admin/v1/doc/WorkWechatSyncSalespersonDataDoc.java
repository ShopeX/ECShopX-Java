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
 * 仅 OpenAPI 文档；同步成员到导购成功 data（恒 2 键）。
 * **update_salesperson_reulst（拼写原样 reulst）=更新行数组；create_salesperson_result=新建行数组**（元素恒 23 键，见 WorkWechatSyncSalespersonRow）。
 * mobile 空白成员跳过不入任一数组。
 */
@Schema(name = "WorkWechatSyncSalespersonData")
public class WorkWechatSyncSalespersonDataDoc {

	@Schema(description = "更新的导购行数组（键名拼写原样 reulst，代码原样）")
	public java.util.List<WorkWechatSyncSalespersonRowDoc> update_salesperson_reulst;

	@Schema(description = "新建的导购行数组")
	public java.util.List<WorkWechatSyncSalespersonRowDoc> create_salesperson_result;
}
