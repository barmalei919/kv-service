box.cfg {
    listen = 3301
}

box.schema.user.grant('guest', 'read,write,execute', 'universe')

box.schema.space.create('kv', {
    if_not_exists = true,
    format = {
        {name = 'key', type = 'string'},
        {name = 'value', type = 'varbinary', is_nullable = true}
    }
})

box.space.kv:create_index('primary', {
    parts = {'key'},
    if_not_exists = true
})