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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改客服参数/业务失败 data（message + status_code，无 code 键；HTTP 仍 200）。绑定校验嵌入 400。
 */
@Schema(name = "WechatKfUpdateBizFailData")
public class WechatKfUpdateBizFailDataDoc {

	@Schema(description = "错误文案：当前账号未绑定公众号或小程序，请先授权绑定（appid 空白，嵌入 400）/ 更改的账号必填 / 更新头像失败（size≤0/临时文件读写失败）/ 请填写需要修改的昵称或头像 / 调用微信客服接口失败: {微信errmsg}（昵称更新 WxErrorException）/ 微信修改客服账号失败 / 微信客服上传头像接口返回无法解析", example = "请填写需要修改的昵称或头像")
	public String message;

	@Schema(description = "嵌入状态码（422 缺省；未绑定分支 400；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
