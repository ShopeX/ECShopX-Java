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
 * 仅 OpenAPI 文档；保存企业微信配置请求体（@FlexibleBody(required=false) Map；**仅 body，无 query 合并**；null → 空 Map）。
 * corpid：必填（trim 空白 → 422「企业微信corpid必填」）；他企已占用 → 422「该企业微信corpid已被其他企业使用」。
 * show：白名单保留但**落库恒 show="1"（输入值被忽略，代码原样）**；avatar_url 等其余键不入库。
 * agents.app.appid 非空且他企已用 → 422「该企业微信appid已被其他企业使用」。
 * 副作用：写 3 个 Redis 键（config:{sha1(companyId)} / configcropid:{corpid} / configappid:{appid}=companyId）+ corpid 变更时删除本企旧 corpid 索引。
 */
@Schema(name = "WorkWechatConfigSetBody")
public class WorkWechatConfigSetBodyDoc {

	@Schema(description = "企业微信 corpid（必填；全局唯一索引）", requiredMode = Schema.RequiredMode.REQUIRED, example = "ww1234567890abcdef")
	public Object corpid;

	@Schema(description = "是否开启（白名单保留但落库恒 1，输入被忽略）", example = "1")
	public Object show;

	@Schema(description = "4 应用配置（缺席子对象按全空串落库）")
	public WorkWechatConfigSetAgentsDoc agents;
}
