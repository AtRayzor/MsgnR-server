using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Infrastructure.Repositories;

public static class SyncQueryReadModelExtensions
{
    extension<TPersistenceModel>(ReadRepository<TPersistenceModel> readRepository)
        where TPersistenceModel : class, ISyncablePersistenceModel<Guid>
    {
        public async ValueTask<SyncQueryReadModel<TReadModel>> ReadSync<TReadModel>(
            ISyncQuerySpecification<TPersistenceModel, TReadModel> spec
        )
            where TReadModel : ISyncReadModel
        {
            var models = await readRepository.ReadManyAsync(spec);
            var (created, updated, deleted) = SeparateByStatus(models);

            return new SyncQueryReadModel<TReadModel>(created, updated, deleted);
        }
    }

    private static (
        IEnumerable<TReadModel>,
        IEnumerable<TReadModel>,
        IEnumerable<TReadModel>
    ) SeparateByStatus<TReadModel>(IEnumerable<TReadModel> readModels)
        where TReadModel : ISyncReadModel
    {
        List<TReadModel> created = [];
        List<TReadModel> updated = [];
        List<TReadModel> deleted = [];

        foreach (var model in readModels)
        {
            switch (model)
            {
                case { ResourceDeletedAt: not null }:
                    deleted.Add(model);
                    break;
                case { ResourceDeletedAt: null, ResourceUpdatedAt: null }:
                    created.Add(model);
                    break;
                case { ResourceDeletedAt: null, ResourceUpdatedAt: not null }:
                    updated.Add(model);
                    break;
            }
        }

        return (created, updated, deleted);
    }
}
