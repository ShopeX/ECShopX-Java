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
 * 仅 OpenAPI 文档；上传素材成功 data（**微信响应剔除 errcode/errmsg 后原样透传**，键由微信接口定义，非固定契约）。
 * 样例键 media_id 为本仓库已证键（删除/列表接口消费）；临时素材/永久素材/图片上传返回键集随微信接口不同。
 */
@Schema(name = "WechatMaterialUploadData")
public class WechatMaterialUploadDataDoc {

	@Schema(description = "素材 media_id（微信返回；本仓库删除/列表接口消费此键）", example = "MEDIA_ID_DEMO")
	public String media_id;
}
