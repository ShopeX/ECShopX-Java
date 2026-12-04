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
 * 仅 OpenAPI 文档；保存企业微信配置成功 data（落库结构 + attachConfig 补键；**无 avatar_url/bg_avatar_url**，与查询端点不同）。
 * show 恒 "1"；company_id=JWT 公司；customer.URL 为相对路径（本端点不拼 host）；token/aes_key 空白随机回显；dianwu 恒追加 h5_url/h5_host/verify_file_name。
 */
@Schema(name = "WorkWechatConfigSetData")
public class WorkWechatConfigSetDataDoc {

	@Schema(description = "是否开启（落库恒 1）", example = "1")
	public String show;

	@Schema(description = "企业微信 corpid（trim 后）", example = "ww1234567890abcdef")
	public String corpid;

	@Schema(description = "公司 id（JWT）", example = "1")
	public Long company_id;

	@Schema(description = "4 应用配置（查询端点同款补键：customer.URL 相对路径/token/aes_key 随机；dianwu h5 三键）")
	public WorkWechatConfigGetAgentsDoc agents;
}
